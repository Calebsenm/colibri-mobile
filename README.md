# colibriUI

**Framework declarativo en Java para Android, sin Gradle.**

Escribes la UI como un árbol de funciones — `Column(...)`, `Primary(...)`, `Card(...)` —
sin `findViewById`, sin `setText`, sin constructores `new View(...)` en tu código de
pantalla. El framework pinta ese árbol con vistas Android reales y lo reconstruye
solo cuando cambia tu estado. Y todo el ciclo (crear, compilar, instalar, probar)
lo orquesta una CLI propia con un pipeline directo: `aapt2 → javac → d8 → zipalign → apksigner`.

```java
import static colibriui.widgets.UI.*;

return Screen(
    Header("Mi App"),
    Center(Column(
        Display(String.valueOf(count.get())),
        Row(
            Danger("−", () -> count.update(n -> n - 1)),
            Gap(16),
            Success("+", () -> count.update(n -> n + 1))
        )
    ))
);
```

> 📖 **Empieza por la [guía de uso](docs/guia.md)**: instalación, primera app paso a
> paso, conceptos, layouts, widgets, navegación, ciclo de vida, tema, CLI, firma y
> troubleshooting. Diseño interno en [`docs/diseno.md`](docs/diseno.md), catálogo en
> [`docs/widgets.md`](docs/widgets.md), CLI en [`docs/cli.md`](docs/cli.md).

---

## Validado con apps reales en un móvil real

El framework no se probó solo compilando: se validó construyendo apps completas y
usándolas en un Xiaomi real (USB debugging). Estas son las mediciones que destaparon
—y verificaron— los arreglos más importantes de la 0.1.0:

### Pulse — app de estrés (14 pantallas)

Live, cámara con detección de rostros, editor de vídeo, mapa con brújula,
dashboard con gráficos, chat por WebSocket, ajustes con persistencia…

- **Barrido final: 12/12 pantallas arrancan y responden** (Splash→Inicio,
  Onboarding, Cámara, Live, Mapa, Perfil, Editor, Preview, Publish, Chat,
  Dashboard, Settings), proceso vivo en todas, **cero crashes** en logcat.
- La cámara destapó el problema clásico de Camera2: preview girado y estirado.
  Corregido con transform por sensor−pantalla (`setPolyToPoly`): imagen derecha,
  sin deformar, y el marco de detección de caras cae sobre el rostro.
- El vídeo destapó dos bugs del reproductor: la barra del sistema se anclaba mal
  en listas (tapaba el pie de los posts) y cada loop dejaba un **hueco negro de
  ~2 s** (medido frame a frame: de 2 frames negros por ciclo a **0 en 12 s** con
  el reproductor propio sobre `TextureView`).
- El feed destapó que el ticker de una pestaña reconstruía la pantalla visible
  cada 2,5 s (medido en logcat: superficie destruida/recreada en metrónomo de
  2,52 s). Corregido con guardas de repintado por pestaña/pantalla y ciclo de
  vida `onShown/onHidden/onUnmount`.

### Clon básico de X

Timeline con like/repost persistentes, detalle con respuestas, componer con
contador, búsqueda con filtro en vivo, avisos, mensajes con chat y respuesta
simulada, perfil propio. Compiló a la primera y se verificó interactuando con él:
publicar, likear, chatear (con auto-respuestas) y navegar entre pestañas sin
perder estado.

Destapó, entre otros:

- La lista virtualizada quedaba clavada en su altura estimada inicial
  (**672 px frente a 3141 px reales**, medido en logcat) dejando medio Inicio
  en negro: `requestLayout()` durante `onLayout` se perdía; ahora se difiere.
- Las pantallas sin `Header` quedaban pisadas por el reloj de la status bar →
  inset superior único en el host.
- `Image` salía con bandas vacías → crop por defecto.
- Una `Row` no podía alinear arriba → `Style.start()` ahora aplica al eje
  cruzado de los contenedores.

### Plantillas de la CLI

`create` genera proyectos funcionales desde el primer minuto:
**counter** (contador con estado), **blank** (vacío), **list** (lista) y
**calculator** (calculadora completa con historial persistido). Son la forma
más rápida de ver el framework funcionando sin escribir una línea.

> Las apps de validación (Pulse, clon de X, showcase) **no se incluyen en el
> repo** por decisión del proyecto; esta sección resume lo que se midió sobre
> ellas. El código del framework sí está completo y es lo que se prueba abajo.

---

## Requisitos

| Pieza | Versión |
|---|---|
| JDK | **21+** (records, sealed classes, pattern matching) |
| Maven | 3.9+ |
| Android SDK | `platform-tools` (adb) + `build-tools` (aapt2/d8/zipalign/apksigner) + plataforma `android-36` |

El SDK se detecta solo: `ANDROID_HOME` → `ANDROID_SDK_ROOT` → `sdk.dir` en
`local.properties` → ruta por defecto de tu SO. Si tu `android.jar` vive en
otro sitio: `-Dandroid.jar=/ruta/android.jar` en cualquier comando Maven.

---

## Quickstart

```bash
# 1) Compila e instala el framework en tu repo Maven local (~/.m2)
mvn clean install

# 2) Crea tu primera app
java -jar cli/target/colibri-cli.jar create mi_app --org com.example
cd mi_app

# 3) Diagnóstico del entorno y primera compilación
java -jar ../cli/target/colibri-cli.jar doctor
java -jar ../cli/target/colibri-cli.jar build
# -> app/build/outputs/colibri/app-debug.apk

# 4) Con un móvil (depuración USB) o emulador conectado:
java -jar ../cli/target/colibri-cli.jar run
```

En Windows también tienes `.\colibri.bat` en la raíz del repo (equivale a
`java -jar cli\target\colibri-cli.jar`). **Sin Gradle:** los proyectos
generados son carpetas planas con `colibri.yaml`, tus fuentes, el manifest,
`res/` y los jars del framework en `libs/` (copiados al crear el proyecto;
si no están, el build los toma de tu `~/.m2`).

> Primer `mvn clean install` con internet: descarga dependencias de Maven.
> Después, todo es local.

---

## Tu primera pantalla

Las pantallas son objetos `Screen` (no Activities). El host único
(`AndroidHost`) mantiene una pila navegable y aplica la safe area
(status bar arriba, gestos/teclado abajo):

```java
public final class HomeScreen extends Screen {
    private final State<Integer> count = State.of(0);

    @Override public void onMount(Runnable rebuild) {
        count.observe(rebuild);   // al cambiar -> recomposición automática
    }

    @Override public Component build() {
        return Screen(
            Header("Mi App"),
            Column(Heading("Contador"), Display(String.valueOf(count.get())))
        );
    }
}
```

Y navegas con `Navigator.push(...)`, `pop()`, `replace(...)`, `popToRoot()`.

Conceptos que explican casi todo el comportamiento (detalle en la guía §4):

- **Rebuild total**: al cambiar un `State` observado, `build()` se vuelve a
  llamar y el árbol se repinta. Las vistas caras (cámara, vídeo, mapas,
  charts) se cachean por igualdad de nodo y no se recrean: misma sesión.
- **Solo repinta lo visible**: ni la cima de la pila ni las pestañas en
  segundo plano reconstruyen la pantalla activa.
- **Ciclo de vida**: `onMount` (una vez) · `onShown`/`onHidden` (visibilidad:
  sensores, tickers, medios) · `onUnmount` (salida de la pila).
- **Pestañas estables**: guarda las instancias de tus pantallas de pestaña
  en campos; su estado sobrevive a cambios de pestaña y rebuilds.

---

## Tema

Tu `AppTheme extends Theme` sobreescribe los tokens que quieras
(`screen()`, `header()`, `card()`, `body()`, `h1()`, `caption()`, `chip()`…)
y se registra en `MainActivity.onCreate` **antes** de `super.onCreate(b)`:

```java
Themes.set(new AppTheme());
super.onCreate(b);
```

Si el sistema está en modo noche y no registras tema propio, se aplica
automáticamente `Theme.dark()`. Paleta en `colibriui.theme.Colors`, helpers en
`StyleBuilders` y tokens de diseño (`Radius`, `Space`, `Gradients`, `Shadows`)
en el módulo `theme`.

---

## Qué incluye

- **~110 widgets semánticos** (`UI.*`): layouts (`Column`, `Row`, `Stack`,
  `Wrap`, `Scroll`, `LazyList` virtualizada, `Grid`), texto, inputs ligados a
  `State` (campos, slider, switch, segmented, rating, pickers, OTP…),
  botones, tarjetas premium, gráficos (`BarChart`, `PieChart`, `Sparkline`,
  `ProgressRing`, `RollingCounter`), mapa estilizado, brújula, waveform y
  partículas.
- **33 iconos oficiales de Material** vectoriales (`Glyph.HEART`, `Glyph.BELL`…)
  que conviven con tus `R.drawable` en cualquier hueco de icono.
- **Cámara Camera2 real**: preview derecha sin deformar en cualquier
  orientación, frontal con espejo, flash, captura a fichero y detección de
  rostros con marco en vivo.
- **Vídeo propio**: loop sin destellos negros, sin controles del sistema
  (construye los tuyos), con pausa automática al salir de pantalla y al
  pasar la app a segundo plano.
- **Persistencia ligera**: `Store` convierte claves en `State<Boolean/Integer/Double/String/List>`
  respaldados en `SharedPreferences`.
- **Red real**: cliente WebSocket puro (RFC 6455) en `core`, sin dependencias.
- **Feedback**: toasts, snackbars (success/error/info), alertas y confirms.
- **Accesibilidad**: `contentDescription(...)` en cualquier componente.

---

## CLI (`colibri`)

| Comando | Qué hace |
|---|---|
| `create <nombre> [--org] [--template] [--min-sdk]` | Nuevo proyecto (counter · blank · list · calculator) |
| `init` | Inicializa un proyecto colibriUI en el directorio actual |
| `build [--release]` | APK con el pipeline directo (sin Gradle) |
| `run` | Compila, instala y lanza en el dispositivo |
| `dev` | Hot-restart: vigila cambios y reinstala solo |
| `devices` / `logs` / `screenshot` | Dispositivos, logcat en vivo, captura PNG |
| `doctor` | Verifica JDK, Maven, SDK, build-tools y adb |
| `config` / `add` / `clean` | Ver configuración · añadir dependencia · limpiar artefactos |

Firma: con `build.signing` en `colibri.yaml` (keystore + alias + **contraseñas
por variable de entorno**), `build --release` firma de verdad; sin él, usa la
clave de depuración generada en `.colibri/` (no válida para publicar).

---

## Usar colibriUI en un proyecto Java existente

La CLI **no necesita que el proyecto nazca de `create`**, pero el pipeline
espera la estructura estándar de colibriUI. Para adoptar un proyecto Android
Java existente (hecho a mano o de Android Studio):

1. Asegura el layout que el pipeline lee tal cual:
   `app/src/main/AndroidManifest.xml`, `app/src/main/res/` y fuentes en
   `app/src/main/java/` (se compilan todos los `.java` recursivamente).
2. Crea el `colibri.yaml` en la raíz — `colibri init` lo genera (ojo: también
   siembra una plantilla; en un proyecto vivo conviene crear el yaml a mano o
   en una carpeta vacía y copiarlo). Sin yaml, `build` se niega a correr.
3. Deja los jars del framework en `<proyecto>/libs/` **o** instálalos una vez
   en tu `~/.m2` (`mvn clean install` en el repo del framework): el build
   busca primero en `libs/` y cae a Maven local.
4. El classpath es **`android.jar` + jars del framework, nada más**: código
   Java que solo usa la API de Android compila tal cual; lo que dependa de
   Gradle (androidx, Material Components, Kotlin) no entra — hay que
   quitar esas dependencias o implementarlas a mano.
5. `build --release` y la firma funcionan igual, con tu keystore en el yaml.

Lo que **no** hace la CLI: convertir un proyecto Gradle (ni tocar su
`build.gradle`), compilar Kotlin, ni generar un AAB (pendiente, ver Estado).

---

## Arquitectura del repositorio

| Módulo | Qué contiene | Depende de |
|---|---|---|
| `core` | Contrato `Component` (sealed), `Style` inmutable, `State` reactivo, `Color`, `Glyph`, cliente WebSocket | — |
| `theme` | `Colors`, `StyleBuilders`, `Theme` (tokens sobreescribibles), registro `Themes` con dark automático | core |
| `widgets` | Catálogo semántico `UI.*` | core, theme |
| `android` | `AndroidHost` (pila + navegación + insets + lifecycle), `AndroidRenderer` exhaustivo, `Navigator`, `Feedback`, `Store`, `ImageLoader`, `VirtualListView`, vistas custom (cámara, vídeo, mapa, brújula, charts…) | core, theme |
| `cli` | CLI `colibri` (picocli, fat jar): scaffolding, pipeline sin Gradle, firma, doctor/dev/screenshot | — |

Para trabajar en el propio framework: `mvn clean install` en la raíz
(Java 21; el módulo `android` compila contra `android.jar` del SDK).
Trampa conocida: el compilador incremental ECJ de VS Code puede contaminar
`android/target/classes` — ante comportamientos raros, reconstruye limpio
ese módulo y recopia su jar a `libs/` de tu app.

---

## Estado (0.1.0)

Verificado en dispositivo real (Xiaomi, USB): core completo con renderer
exhaustivo, navegación por pila y pestañas con ciclo de vida, tema
sobreescribible, cámara/video/listas/gráficos funcionando, CLI completa con
firma release por entorno, y 3 apps completas construidas y medidas sobre el
framework (ver *Validado con apps reales*).

Pendiente, sin humo: reconciliación fina (hoy rebuild total), tests
instrumentados en dispositivo, soporte **AAB** (requiere bundletool),
pull-to-refresh real, publicación en Maven Central, y streaming RTMP/WebRTC,
Google Maps o push reales (hoy: simulados/estilizados a propósito).

Detalle y decisiones en [`docs/diseno.md`](docs/diseno.md) §9; historial en
[`CHANGELOG.md`](CHANGELOG.md).

## Licencia

MIT — ver [`LICENSE`](LICENSE).
