# La CLI — `colibri`

La CLI es el pegamento entre el desarrollador y el pipeline de build. Pocos comandos, salida limpia
estilo Flutter, cero configuración manual y **sin Gradle**: el build es directo
(`aapt2 → javac → d8 → zipalign → apksigner`).

## 1. Estructura del módulo `cli`

```
cli/
└── src/main/java/colibriui/cli/
    ├── Main.java                  # picocli: registro de subcomandos + handler de errores
    ├── BuildInfo.java             # versión (en sincronía con el pom padre)
    ├── config/
    │   ├── ColibriConfig.java     # modelo tipado de colibri.yaml (records anidados)
    │   └── ConfigLoader.java      # lectura/escritura con SnakeYAML (modo mapa), findProjectRoot()
    ├── template/
    │   ├── ProjectScaffolder.java # genera árbol, manifest, res, fuentes y libs/
    │   └── Templates.java         # plantillas (MainActivity, HomeScreen x3, AppTheme, manifest…)
    ├── process/
    │   └── ProcessRunner.java     # ejecución centralizada de procesos externos
    ├── android/
    │   ├── Adb.java               # wrapper adb (devices, install, launch, logcat)
    │   └── SdkLocator.java        # ANDROID_HOME / sdk.dir / rutas por defecto, build-tools, android.jar
    ├── build/
    │   ├── AndroidBuildPipeline.java  # aapt2 + javac + d8 + zip + zipalign + apksigner
    │   └── FrameworkJars.java         # localiza core/theme/widgets/android (libs/, ~/.m2, COLIBRI_HOME)
    ├── ui/
    │   └── Console.java           # ✓/→/⚠ con ANSI, respeta NO_COLOR
    └── commands/
        ├── CreateCommand.java  InitCommand.java   RunCommand.java    BuildCommand.java
        ├── DevicesCommand.java LogsCommand.java   DoctorCommand.java CleanCommand.java
        ├── AddCommand.java     ConfigCommand.java
```

Se empaqueta como **fat jar** con `maven-shade-plugin`: `cli/target/colibri-cli.jar`
(`java -jar colibri-cli.jar …`; en la raíz del repo tienes `colibri.bat` / `colibri` como wrappers).

## 2. `colibri.yaml` — única fuente de verdad del proyecto

```yaml
name: mi_app
version: 1.0.0
org: com.example
android:
  minSdk: 24
  targetSdk: 36
  compileSdk: 36
  applicationId: com.example.mi_app
  permissions:
    - INTERNET
theme:
  entry: com.example.mi_app.AppTheme
dependencies: []
build:
  javaVersion: 21
  kotlinInterop: false
```

Lo lee/escribe `ConfigLoader` (mapa SnakeYAML → records construidos a mano; claves ausentes tienen
defaults sensatos). `findProjectRoot()` sube directorios hasta encontrar el yaml, así los comandos
funcionan desde cualquier subcarpeta del proyecto.

## 3. Comandos

| Comando | Qué hace |
|---|---|
| `colibri create <nombre> [--org com.x] [--min-sdk 24] [--template counter|blank|list|calculator]` | Genera el proyecto completo (fuentes, manifest, res, `.gitignore`, README), copia los jars del framework a `libs/` si están en `~/.m2`, y escribe `colibri.yaml`. La plantilla `calculator` genera la app completa (lógica + UI pulida + tema oscuro) lista para compilar. |
| `colibri init` | Igual que create, pero sobre el directorio actual (nombre = carpeta). |
| `colibri dev [-d serial]` | **Hot restart**: build+install+launch inicial y luego vigila `app/src`, manifest y yaml; ante cada cambio recompila, reinstala y relanza solo (debounce 400ms). Ctrl+C sale. |
| `colibri screenshot [-o salida.png] [-d serial]` | Captura PNG de la pantalla del dispositivo (`adb exec-out screencap -p`). |
| `colibri run [-d serial] [--release] [--no-launch]` | Busca dispositivo → compila → `adb install -r` → `am start` → stream de logcat (Ctrl+C sale). |
| `colibri build [--release]` | Solo compila: deja el APK en `app/build/outputs/colibri/app-<debug\|release>.apk`. |
| `colibri devices` | Lista `adb devices -l` con marca online/offline. |
| `colibri logs [-d serial] [-f TAG]` | `adb logcat -v color` en vivo (filtro `-s` opcional). |
| `colibri doctor` | Diagnóstico: Java ≥ 21, SDK, adb, build-tools (aapt2/d8/zipalign/apksigner), android.jar, jars del framework, dispositivos. |
| `colibri clean` | Borra `build/` y `app/build/` (no toca `.colibri/` ni `libs/`). |
| `colibri add group:artifact@version` | Añade la coordenada a `dependencies:` en el yaml (la resolución externa es MVP futuro). |
| `colibri config [--edit]` | Imprime el yaml o lo abre en `$EDITOR` (notepad en Windows). |

### 3.1 `create` — estructura generada

```
mi_app/
├── colibri.yaml
├── .gitignore  README.md
├── libs/                       # core/theme/widgets/android jars (si disponibles)
└── app/src/main/
    ├── AndroidManifest.xml     # package + permisos del yaml + MainActivity lanzable
    ├── res/values/strings.xml
    ├── res/drawable/ic_launcher.xml   # icono vectorial por defecto
    └── java/com/example/mi_app/
        ├── MainActivity.java   # extends AndroidHost, registra AppTheme, rootScreen()
        ├── HomeScreen.java     # plantilla counter | blank | list
        └── AppTheme.java       # extends Theme con overrides de ejemplo
```

La plantilla *counter* genera la pantalla con estado de contador (Heading + Display + botones −/+)
usando el patrón `Screen` + `onMount(rebuild)` y el tema vía `Themes.current()`.

## 4. Pipeline de build directo (`AndroidBuildPipeline`)

1. **Localizar herramientas**: SDK (`ANDROID_HOME`/`ANDROID_SDK_ROOT`/`local.properties` `sdk.dir`/
   ruta por defecto por SO) → `build-tools` más reciente + `platforms/android-<compileSdk>/android.jar`.
2. **`aapt2 compile`** de `res/` y **`aapt2 link`** con el manifest (min/target SDK del yaml).
3. **`javac` en proceso** (`ToolProvider`, `--release 21`, classpath = android.jar + jars del framework
   desde `libs/` del proyecto o `~/.m2`).
4. **`d8`** (vía `java -cp lib/d8.jar com.android.tools.r8.D8`, `--min-api` del yaml) sobre las clases
   de la app **y** los jars del framework.
5. **Zip** de los `.dex` dentro del APK base de `aapt2 link`, conservando `resources.arsc` **STORED
   (sin comprimir)**: para `targetSdk ≥ 30` el PackageManager rechaza APKs cuyo `resources.arsc`
   va comprimido (verificado en dispositivo real: "Targeting R+ requires resources.arsc … stored uncompressed").
6. **`zipalign -f 4`**.
7. **`apksigner sign`** con clave de depuración generada automáticamente en `.colibri/debug.keystore`
   (alias `androiddebugkey`, contraseña `android`) si no existe. La firma release real y el AAB
   quedan como evolución (configurable vía `build:` en el yaml).

Salida: `app/build/outputs/colibri/app-<debug|release>.apk` (+ `.idsig` v4). Intermedios en `build/colibri/`.

> **Por qué directo y no Gradle:** cero dependencias de build en la máquina del usuario (ni Gradle ni
> plugins que descargar), arranque en frío rápido y control total del pipeline. El framework se
> instala una vez con `mvn install` y la CLI lo consume desde `~/.m2` o `libs/`.

## 5. Piezas compartidas

- **`ProcessRunner`**: `run()` captura salida combinada (stdout+stderr en un stream, sin interbloqueos)
  y `runInteractive()` hereda IO para procesos vivos (logcat). Todo comando externo pasa por aquí.
- **`SdkLocator`**: casca el SDK sin configuración en macOS/Linux/Windows; `exe()` añade `.exe`;
  `platformJar(sdk, compileSdk)` prefiere la plataforma exacta y si no, la más alta disponible.
- **`Adb`**: `install()` comprueba literalmente `Success` en la salida (adb devuelve 0 incluso con
  fallos de instalación).
- **`Console`**: códigos ANSI con respeto a `NO_COLOR`; salida `✓/→/⚠/✗` tipo Flutter.

## 6. Uso real

```bash
$ colibri create mi_app --org com.acme
Creando proyecto colibriUI: mi_app
→ Generando estructura de directorios...
✓ Estructura creada
→ Copiando jars del framework a libs/...
✓ 4 jars copiados a libs/
→ Escribiendo colibri.yaml...
✓ Configuración guardada
✓ Proyecto 'mi_app' listo.

Próximos pasos:
  • cd mi_app
  • colibri run

$ cd mi_app && colibri doctor
colibri doctor
✓ Java 27 (se requiere 21+)
✓ Android SDK: C:\Users\yo\AppData\Local\Android\Sdk
✓ adb: …\platform-tools\adb.exe
✓ build-tools: …\build-tools\36.0.0 (aapt2, d8, zipalign, apksigner)
✓ android.jar: …\platforms\android-36\android.jar
✓ Jars del framework en ~/.m2 (colibriui 0.1.0)
✓ Todo listo.

$ colibri run
→ Buscando dispositivos...
✓ Dispositivo: emulator-5554 (sdk_gphone64_x86_64)
→ Compilando (debug)...
✓ APK listo: …\app\build\outputs\colibri\app-debug.apk
→ Instalando...  ✓ Instalado
→ Lanzando app... ✓ App lanzada
Streaming logs (Ctrl+C para salir): …
```

## 7. Decisiones de diseño

| Decisión | Por qué |
|---|---|
| **picocli** | Anotaciones, ayuda automática, subcomandos, exit codes limpios. |
| **Pipeline directo sin Gradle** | Sin descargas de plugins/wrappers; build reproducible con solo JDK + SDK. |
| **`colibri.yaml` como fuente única** | El usuario no toca manifests de build salvo casos avanzados. |
| **`ProcessRunner` centralizado** | Una sola superficie de ejecución externa → testeable y consistente. |
| **`SdkLocator` con fallbacks por SO** | Funciona sin configurar nada en la ruta estándar de cada sistema. |
| **`doctor` exhaustivo** | El 80 % de los problemas de un usuario nuevo son de entorno. |
| **Jars en `libs/` al crear** | El proyecto es autocontenido tras `create` (salvo JDK/SDK). |
