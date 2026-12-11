# Guía de colibriUI

**Framework declarativo en Java para Android.** Escribes la UI como un árbol de
componentes con funciones estáticas (`Column(...)`, `Primary(...)`, `Card(...)`),
sin `findViewById`, sin `setText`, sin constructores `new View(...)` en tu código
de pantalla. El framework pinta ese árbol con vistas Android reales y lo
**reconstruye solo** cuando cambia tu estado.

Sin Gradle: el build es un pipeline directo (`aapt2 → javac → d8 → zipalign →
apksigner`) orquestado por la CLI `colibri`.

---

## 1. Requisitos e instalación

### Requisitos

| Pieza | Versión |
|---|---|
| JDK | **21+** (records, sealed classes, pattern matching) |
| Maven | 3.9+ |
| Android SDK | `platform-tools` (adb) + `build-tools` (aapt2, d8, zipalign, apksigner) + una plataforma (`android-36` por defecto) |

El SDK se detecta solo, en este orden: `ANDROID_HOME` → `ANDROID_SDK_ROOT` →
`sdk.dir` en `local.properties` → ruta por defecto de tu SO
(`%LOCALAPPDATA%\Android\Sdk` en Windows, `~/Android/Sdk` en Linux).
Si tu `android.jar` vive en otro sitio, cualquier módulo Maven lo acepta con
`-Dandroid.jar=/ruta/a/android.jar`.

### Instalar el framework en tu repo local

```bash
cd colibriUI
mvn clean install        # instala core/theme/widgets/android/cli en ~/.m2
```

> **Trampa conocida**: el compilador incremental ECJ de VS Code puede contaminar
> `android/target/classes` con clases rotas. Si el APK se comporta raro tras
> editar solo el módulo `android`, reconstruye con `mvn -pl android -am clean install`
> y vuelve a copiar el jar a `libs/` de tu app.

### Comprobar el entorno

```bash
java -jar cli/target/colibri-cli.jar doctor
```

El `doctor` verifica JDK, Maven, SDK, build-tools y dispositivos adb.

En Windows tienes `.\colibri.bat` en la raíz del repo (equivale al `java -jar`).

---

## 2. Crear tu primera app

```bash
java -jar cli/target/colibri-cli.jar create mi_app --org com.example
cd mi_app
java -jar ../cli/target/colibri-cli.jar build     # → app/build/outputs/colibri/app-debug.apk
java -jar ../cli/target/colibri-cli.jar run       # compila + instala + lanza
```

Plantillas (`--template`): `counter` (contador, la opción por defecto),
`blank` (vacía para empezar desde cero), `list` (lista con items),
`calculator` (calculadora completa con historial persistido).

### Estructura del proyecto generado

```
mi_app/
├── colibri.yaml                     # configuración del proyecto
├── libs/                            # jars del framework (copiados al crear)
│   ├── core-0.1.0.jar
│   ├── theme-0.1.0.jar
│   ├── widgets-0.1.0.jar
│   └── android-0.1.0.jar
└── app/
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/mi_app/
        │   ├── MainActivity.java    # tu única Activity (AndroidHost)
        │   ├── AppTheme.java        # tokens visuales de tu app
        │   └── HomeScreen.java      # primera pantalla
        └── res/
            ├── drawable/ic_launcher.xml
            └── values/{strings,themes}.xml
```

### `colibri.yaml` completo

```yaml
name: mi_app
version: 1.0.0
org: com.example
android:
  minSdk: 24            # por defecto 24
  targetSdk: 36
  compileSdk: 36
  applicationId: com.example.mi_app
  permissions: [INTERNET]   # se vuelcan como <uses-permission>
theme: {entry: com.example.mi_app.AppTheme}
dependencies: []
build:
  javaVersion: 21
  kotlinInterop: false
  signing:              # opcional; firma release real con build --release
    storeFile: /ruta/a/mi-keystore.jks
    keyAlias: colibri
    storePasswordEnv: COLIBRI_STORE_PASSWORD   # nombre de la variable de entorno
    keyPasswordEnv: COLIBRI_KEY_PASSWORD
```

- `build --release` con `signing` configurado firma con tu keystore (las
  contraseñas van **por entorno**, nunca en el yaml).
- Sin `signing`, release usa la clave de depuración generada en
  `.colibri/debug.keystore` (válida para pruebas, **no** para publicar).

---

## 3. Tu primera pantalla, paso a paso

### 3.1 `MainActivity`: una sola Activity

Tu app tiene **una** Activity (`AndroidHost`). Las pantallas son objetos
`Screen`, no Activities. El tema se registra **antes** de `super.onCreate`:

```java
package com.example.mi_app;

import android.os.Bundle;
import colibriui.android.AndroidHost;
import colibriui.core.Screen;
import colibriui.theme.Themes;

public final class MainActivity extends AndroidHost {

    @Override
    protected void onCreate(Bundle b) {
        Themes.set(new AppTheme());       // ANTES de super.onCreate
        super.onCreate(b);
    }

    @Override
    protected Screen rootScreen() {
        return new HomeScreen();
    }
}
```

### 3.2 `AppTheme`: tus tokens visuales

`Theme` es una clase con métodos de estilo sobreescribibles (tokens semánticos).
Sobreescribe solo los que quieras:

```java
package com.example.mi_app;

import static colibriui.theme.Colors.*;
import static colibriui.theme.StyleBuilders.*;

import colibriui.core.Color;
import colibriui.core.Style;
import colibriui.theme.Theme;

public final class AppTheme extends Theme {

    @Override public Style screen()  { return Style.empty().bg(Color.hex("#0D0D1A")); }
    @Override public Style header()  { return bg(Color.hex("#1A1A2E")).pad(16); }
    @Override public Style card()    { return bg(Color.hex("#1E1E2E")).pad(16).round(16).elevation(2); }
    @Override public Style body()    { return font(16, false).fg(Color.hex("#E8E8F0")); }
    @Override public Style caption() { return font(12, false).fg(Color.hex("#9E9EB8")); }
    @Override public Style subhead() { return font(18, true).fg(WHITE); }
}
```

Métodos de `Theme` disponibles: `display()`, `h1()`, `h2()`, `subhead()`,
`body()`, `caption()`, `label()`, `primary()`, `danger()`, `success()`,
`muted()`, `screen()`, `card()`, `header()`, `content()`, `item()`, `list()`,
`chip()`. `Themes.current()` devuelve el tema activo en cualquier punto;
si el sistema está en modo noche y no registraste tema propio, se aplica
automáticamente `Theme.dark()`.

### 3.3 `HomeScreen`: estado + árbol declarativo

```java
package com.example.mi_app;

import static colibriui.widgets.UI.*;

import colibriui.core.Component;
import colibriui.core.Screen;
import colibriui.core.State;

public final class HomeScreen extends Screen {

    private final State<Integer> count = State.of(0);

    @Override
    public void onMount(Runnable rebuild) {
        count.observe(rebuild);       // al cambiar count -> se reconstruye la UI
    }

    @Override
    public Component build() {
        return Screen(
            Header("Mi App"),
            Center(Column(
                Display(String.valueOf(count.get())),
                Gap(16),
                Row(
                    Danger("−", () -> count.update(n -> n - 1)),
                    Gap(16),
                    Success("+", () -> count.update(n -> n + 1))
                )
            ))
        );
    }
}
```

Eso es todo: `count.update(...)` dispara el callback de `onMount` (el host
salta al hilo UI y repinta el árbol). No hay `notifyDataSetChanged` ni listeners
manuales en la UI.

---

## 4. Conceptos mentales (léelo: explica el 90% de los comportamientos)

### 4.1 El árbol de componentes

Toda la UI es un `Component` inmutable. Los widgets de `UI.*` crean nodos
(records) de un contrato sealed; el renderer de Android convierte cada nodo en
su `View` real (TextView, Button, LinearLayout, Toolbar…). Tu código nunca
manipula vistas: describes estado y estructura, el framework pinta.

### 4.2 `Screen` no es una `Activity`

- Una sola Activity (`AndroidHost`) mantiene una **pila** de `Screen`.
- `Navigator.push/pop/replace/popToRoot` mueven la pila.
- El botón atrás del sistema desempila automáticamente.

### 4.3 `State` y el modelo de rebuild

`State<T>` es un valor observable (`of`, `get`, `set`, `update`, `observe`,
`unsubscribe`). El modelo es **rebuild total**: cuando un `State` observado
cambia, el host vuelve a llamar a `build()` y reemplaza el árbol entero.

Consecuencias prácticas (importantes):

1. **Observa en `onMount`**, no en `build()` (si no, acumulas observers).
2. Solo `observe(rebuild)` los estados que deben redibujar tu pantalla.
   Estados de alta frecuencia que no necesitan repintado (p. ej. el rumbo de
   la brújula) se pintan solos sin rebuild: `CompassView` observa su `State`
   internamente y se invalida — tú **no** lo observes para rebuild o
   reconstruirás todo el árbol en cada evento de sensor.
3. Las **vistas caras se cachean** por igualdad de nodo (cámara, vídeo, mapas,
   charts, brújula, waveform, partículas): si el nodo se reconstruye igual,
   se reutiliza la misma vista (misma sesión de cámara/player). Ojo: dos
   nodos `Video(url)` con la **misma URL comparten instancia** — en una lista
   eso significa que el player se mueve de fila, no que haya dos sonando.
4. Las pantallas en segundo plano **no repintan**: el host solo reconstruye
   la pantalla cima de la pila, y `renderTabs` solo la pestaña visible.
   Tus timers pueden seguir actualizando estados; la UI se pondrá al día al
   volver a ser visible.

### 4.4 Ciclo de vida de una pantalla

| Hook | Cuándo | Para qué |
|---|---|---|
| `onMount(rebuild)` | Una vez, al entrar en la pila o al seleccionarse su pestaña por primera vez | Observar estados |
| `onShown()` | Al hacerse visible (push, vuelta tras pop, cambio de pestaña) | Arrancar lo visible: sensores, ticker, cámara |
| `onHidden()` | Al dejar de ser visible (push encima, cambio de pestaña, antes de salir) | Soltar lo visible: cerrar sensores, parar timers |
| `onUnmount()` | Al salir definitivamente de la pila (pop/replace) | Liberar recursos permanentes |

Ejemplo de sensor bien hecho:

```java
@Override public void onShown() {
    if (activity != null && handle == null) handle = Sensors.startHeading(activity, heading);
}
@Override public void onHidden() {
    if (handle != null) { handle.close(); handle = null; }
}
```

---

## 5. Layouts

| Widget | Qué hace |
|---|---|
| `Column(children...)` | Vertical, de arriba abajo |
| `Row(children...)` | Horizontal. **Centra en vertical por defecto** |
| `Stack(children...)` | Superpone hijos (FrameLayout) |
| `Center(child)` | Centra su hijo en ambos ejes |
| `Align(child[, x, y[, widthFactor, heightFactor]])` | Alinea un hijo por fracciones −1…1 dentro del espacio disponible |
| `Positioned(child, left, top, right, bottom)` | Ancla un hijo de un `Stack` a los bordes (dp; `null` = sin anclar; ambos bordes opuestos lo estiran) |
| `Expanded(child[, flex])` | Ocupa el espacio sobrante (solo como hijo directo de `Row`/`Column`) |
| `Spacer()` | Muelle flexible (como `Expanded` vacío) |
| `Gap(dp)` | Hueco fijo entre hijos |
| `Wrap(children...)` | FlowLayout: salta de línea al llegar al ancho (chips, botones) |
| `Scroll(child)` | Scroll vertical de un hijo |
| `ScrollHorizontal(child)` | Scroll horizontal de un hijo (ideal para filas de chips/imágenes) |
| `LazyList(items, renderer)` | Lista **virtualizada** en un `ScrollView`: solo existen las vistas visibles |
| `List(children...)` | Columna con scroll (sin virtualizar: para listas cortas) |
| `Grid(columns, children...)` | Rejilla por filas |

Reglas que evitan el 80% de los problemas de layout:

- `Expanded` solo funciona como hijo **directo** de `Row`/`Column`. Dentro de
  un `Card(...)` o envuelto en otro contenedor, usa otro enfoque.
- Una `Row` centra sus hijos en vertical. Para alinear arriba (p. ej. avatar
  junto al nombre en una fila de post), pide explícitamente la alineación de
  inicio: `Row(...).style(Style.empty().start())`.
- `Wrap` es la salida cuando una `Row` de botones/chips desborda: fluye a dos
  líneas en vez de recortarse.
- `LazyList` virtualiza, pero cada item se mide por su altura real al entrar
  en pantalla; la altura total usa estimaciones para lo no medido. Para
  listas cortas (<50) da igual; para miles, es imprescindible.
- El contenido respeta la **safe area**: el host aplica el inset de la status
  bar arriba y el de gestos/teclado abajo. Las pantallas a pantalla completa
  (cámara, live) también quedan bajo la status bar por defecto; si necesitas
  sangrado total, dibújalo sabiendo que el reloj quedará encima.

---

## 6. Texto, estilos y modificadores

### Texto (con token del tema aplicado)

`Display`, `Heading`, `Subheading`, `Body`, `Caption`, `Label` — cada uno con
versión de texto y versión con `Color` explícito:
`Body("Hola")`, `Body("Hola", RED)`, `Heading("Título")`…

### Estilos (`Style`, inmutable y encadenable)

```java
Body("Hola")
    .style(Style.empty().bold().font(18).fg(Color.hex("#FF8800")))
    .padding(16);                       // atajo de estilo sobre el componente
```

Métodos de `Style`: `bold()`, `italic()`, `font(size)`, `font(size, bold)`,
`fg(color)`, `bg(color)`, `align(...)` / `start()` / `center()` / `end()`,
`pad(...)`, `margin(...)` vía `.margin()`, `round(radius)`, `elevation(dp)`,
`width(dp)`, `height(dp)`, `opacity(0..1)`, `border(w, color)`.
En contenedores, `align` fija la gravedad del eje cruzado (ver §5).

`Color` es el record propio del framework (`Color.hex("#1D9BF0")`,
`Color.rgb(r,g,b)`, `Color.rgba(...)`) — no `java.awt` (no existe en Android).
La paleta `colibriui.theme.Colors` trae constantes (`WHITE`, `BLACK`, `INDIGO`,
`RED`, `GREEN`, `GRAY`, `GRAY_LIGHT`…).

### Modificadores de `Component` (aplican a cualquier nodo)

| Modificador | Efecto |
|---|---|
| `.style(Style)` | Aplica un estilo al nodo |
| `.padding(all)` / `.padding(h, v)` | Relleno interior |
| `.margin(all)` | Margen exterior |
| `.onClick(Runnable)` | Hace interactivo cualquier nodo (una fila, una imagen…) |
| `.contentDescription(String)` | Accesibilidad (lector de pantalla) |
| `.fadeIn([ms])`, `.slideUp()`, `.scaleIn()`, `.press()` | Animación de entrada |
| `.shimmer()` | Brillo pulsante (skeletons) |
| `.ripple(Color)` | Ondita táctil Material |
| `.longPress(Runnable)` | Acción al mantener pulsado (menús contextuales, borrar…) |
| `.disabled([boolean])` | Atenúa y desactiva el subárbol (restaurable con `disabled(false)`) |

---

## 7. Entradas y controles (todos bindean a un `State`)

| Widget | Binding |
|---|---|
| `Field(placeholder[, state])` | `State<String>` |
| `Password(...)`, `FieldPassword(...)` | `State<String>` |
| `TextArea(...)` | `State<String>` multilínea |
| `FieldNumber(...)` | `State<String>` numérico |
| `FieldOTP(length, state)` | `State<String>` • código por casillas |
| `SearchBar(placeholder, onQuery)` | Consumer con debounce de 300ms |
| `Check(label, state)` | `State<Boolean>` |
| `Toggle(label, state)` | `State<Boolean>` (switch) |
| `Slider(min, max[, step], state)` | `State<Double>` |
| `Dropdown(placeholder[, options][, state])` | `State<String>` |
| `Radio(label, state, value)` | `State<Object>` (`value.equals(state.get())`) |
| `Segmented(options, selectedState)` | `State<Integer>` |
| `ChipGroup(options, selectedState)` | `State<String>` |
| `RatingInput(state[, max])` | `State<Integer>` (estrellas tocables) |
| `DatePicker(state)`, `TimePicker(state)` | `State<String>` ISO (`2026-12-10`, `18:30`) |

Patrón de uso (sin listeners manuales: el `State` es la única fuente de verdad):

```java
private final State<String> name = State.of("");
private final State<Boolean> dark = State.of(true);
private final State<Double> volume = State.of(70.0);

@Override public void onMount(Runnable rebuild) {
    name.observe(rebuild); dark.observe(rebuild); volume.observe(rebuild);
}

// en build():
Field("Tu nombre", name),
Toggle("Tema oscuro", dark),
Slider(0, 100, volume)
```

### Teclado, foco y `SearchBar`

Puedes observar en `onMount` el mismo `State` que enlaza un campo sin romper
la escritura: el framework marca como **eco** los cambios que nacen dentro del
propio `EditText` y difiere el repintado derivado de esa pulsación. El `State`
se actualiza al instante (guardar y validar leen el valor tecleado correcto),
pero el árbol no se reconstruye en mitad del commit del IME —si lo hiciera,
Android desconectaría el campo y cerraría el teclado en cada tecla—. El
repintado pendiente se aplica al cerrarse el teclado o en el siguiente cambio
que no sea tecleo; en la práctica esto solo afecta a contadores/errores en
vivo derivados exclusivamente del campo que estás escribiendo.

En rebuilds legítimos con el teclado abierto (otro estado, cambio de pestaña)
el host captura foco y selección antes de desmontar y los restaura tras el
layout; el teclado solo se reabre si estaba abierto. Las pestañas usan las
mismas reglas.

`SearchBar(placeholder, onQuery)`: la identidad del nodo es solo el
placeholder (el `Consumer` queda fuera de la igualdad, porque los lambdas se
recrean en cada `build()`), así la vista no se recrea al teclear y el callback
invocado tras el debounce es siempre el vigente. Evita dos `SearchBar` con el
mismo placeholder y callbacks distintos: usa placeholders distintos o un
`Field` enlazado a `State`.

### Botones

`Primary` (relleno), `Danger`, `Success`, `Ghost` (texto transparente),
`IconBtn(glyph|iconRes, action)`, `Fab(glyph|iconRes, action)`,
`FabExtended(glyph, label, action)`.

---

## 8. Contenedores y widgets compuestos

- **Estructura**: `Screen(header, body)`, `Header(title[, leading, actions...])` (barra superior con slots: leading a la izquierda, acciones a la derecha)
  índigo), `Card(...)`, `ElevatedCard(...)`, `GradientCard([gradient,] ...)`,
  `ImageCard(url, title, subtitle, action)`, `Hero(header, body[, heightDp])`.
- **Filas de contenido**: `Item(icono, título, subtítulo[, action])`,
  `Section(title, items...)`, `Divider()`, `Badge(child, label)`,
  `Pill(label[, color])`, `Chip(label[, onClose])` / `Tag(...)`, `StatusDot(color[, label])`.
- **Listas y navegación interna**: `Tabs/BottomNav/TopTabs(selected, Tab...)`.
  Un `Tab` es `Tab(glyph|iconRes, label, () -> pantalla)`. **Guarda las
  instancias de tus pantallas de pestaña en campos** (`private final FeedScreen feed = new FeedScreen();`)
  y pasa `() -> feed`: así su estado sobrevive a cambios de pestaña y rebuilds.
- **Perfil y estadísticas**: `ProfileCard(avatarUrl, name, role, action)`,
  `StatCard(value, label, trend, icono)`, `Stat(label, value[, trend])`,
  `Trend(text[, positive])`, `RollingCounter(target[, decimals])` (cuenta animada).
- **Social/feedback visual**: `NotificationCard(icono, título, cuerpo, tiempo...)`,
  `AvatarWithLabel(url, name, subtitle)`, `PricingCard(plan, price, features, ...)`,
  `Timeline(Step...)`, `Stepper(current, total, labels...)`, `Breadcrumb(path...)`.
- **Plegables y overlays**: `Accordion(title, content[, expandedState])`,
  `BottomSheet(openState, children...)` (panel inferior con scrim),
  `Dialog(openState, title, content, actions...)` (diálogo centrado declarativo; va en un `Stack` sobre el contenido),
  `LoadingOverlay(child, loadingState)`, `AnimatedVisibility(visible, child)`,
  `AnimatedCrossfade(first, second, showFirst)`.
- **Vacíos y carga**: `EmptyState(icono, título, subtítulo[, acción])`,
  `ErrorState(icono, título, subtítulo, retryAction)`, `Loading([mensaje])`,
  `ProgressBar(0..1)`, `ProgressRing(progress[, sizeDp])`,
  `Skeleton(w, h[, radius])`, `SkeletonCard()` (shimmer que se cancela al salir de pantalla),
  `PullToRefresh(child, onRefresh)` (MVP honesto: hoy renderiza el hijo; el
  gesto necesita `SwipeRefreshLayout` de androidx y está pendiente).
- **Drawer**: `Drawer(children...)` es hoy una columna lateral simple
  (sin gesto lateral todavía); `DrawerHeader(url, name, email)` es su cabecera.

---

## 9. Imágenes, vídeo y cámara

### Imágenes (`Image`, `Avatar`, `ImageRounded`)

- `Image(url)` carga de red con caché en memoria (LRU) y disco; si la URL es
  un asset local, se lee de `assets/`. Por defecto recorta (**center-crop**):
  dale **ancho y alto** en el estilo, o la vista colapsará a su tamaño
  intrínseco:
  `Image(url).style(Style.empty().width(330).height(195))`.
  El encaje en el marco se elige con `Image(url, ImageFit.COVER|CONTAIN|FILL)`
  (COVER recorta, CONTAIN cabe entero escalando, FILL estira deformando).
- `Avatar(url|glyph|iconRes[, sizeDp])`: foto recortada en círculo; si la URL
  falla, muestra una persona vectorial de placeholder (ya no un icono roto).
- `ImageRounded(url[, radiusDp[, heightDp]])`: imagen con esquinas redondeadas.

### Vídeo (`Video`, `VideoThumbnail`)

- `Video(url)` reproduce **en loop** con un reproductor propio sobre
  `TextureView` (retiene el último frame en vez del destello negro de
  `VideoView` al re-bufferar una URL remota) y **sin controles del sistema**:
  construye los tuyos (play/pausa, scrubber) como hace el ejemplo de Pulse.
- El reproductor se pausa solo si la vista sale de la ventana de verdad
  (cambio de pestaña/pantalla, app a segundo plano) tras 600ms, y reanuda al
  volver. Los rebuilds no lo reinician.
- `VideoThumbnail(url, thumbnailUrl, onPlay)`: miniatura con scrim y botón de
  play; patrón típico de feed — al tocar, sustituyes por `Video`.

### Cámara (`CameraPreview`)

```java
private final State<Boolean> front = State.of(false);
private final State<Boolean> flash = State.of(false);
private final State<Integer> captureSignal = State.of(0);
private final State<String> photoPath = State.of("");

// en build():
CameraPreview(front, flash, captureSignal, photoPath, /*faceDetect*/ true)

// disparar una captura:
captureSignal.update(n -> n + 1);   // la ruta del JPEG aparece en photoPath
```

- Preview **derecha y sin deformar** en cualquier orientación (compensa la
  orientación del sensor frente a la de pantalla; espejo en cámara frontal).
- `faceDetect=true` activa detección de rostros de Camera2 (`STATISTICS_FACES`)
  con marco verde sobre cada cara (hay que pedir el permiso `CAMERA` en el
  manifest — la plantilla de CLI de cámara y los ejemplos lo incluyen).
- Cambia `front`/`flash` en cualquier momento: la sesión se reconfigura sola.

### Extras visuales

- `Waveform([heightDp[, color]])` — onda animada (se pausa fuera de pantalla).
- `Particles([color, count])` — partículas flotantes (corazones por defecto).
- `Compass(heading[, sizeDp])` — brújula vectorial; el `State<Double>` de rumbo
  se repinta solo (ver §4.3 y §13).

---

## 10. Gráficos y mapa

```java
BarChart(values)                              // barras, indigo por defecto, 140dp
BarChart(values, Color.hex("#26A69A"), 120)
PieChart(values, colors)                      // tarta (se mide cuadrada)
PieChart(values, colors, 160)
Sparkline(values[, color[, heightDp]])        // mini línea
RollingCounter(12480)                         // número que cuenta animado
Map(pins, selectedState)                      // mapa estilizado
```

`MapPin(x, y, label, live)` usa coordenadas normalizadas (0..1) sobre el área
del mapa; tocar un pin selecciona su índice en el `State`.

> Nota honesta: el mapa es **estilizado**, no Google Maps (sin SDK externo, a
> propósito: el framework solo depende de `android.jar`). RTMP/WebRTC y
> notificaciones push reales tampoco están incluidos hoy.

---

## 11. Iconos: `Glyph` y recursos `R.drawable`

El enum `Glyph` (33 valores: `HOME, PERSON, SETTINGS, SEARCH, EMAIL, CAMERA,
BACK, FORWARD, CHECK, STAR, BELL, HEART, CALENDAR, PIN, TRASH, EDIT, SHARE,
PLUS, CLOSE, INFO, WARNING, MENU, SEND, LOCK, PHONE, EYE, CHAT, CLOCK, FOLDER,
COIN, CHART, PLAY, PAUSE, CIRCLE`) se dibuja vectorialmente con las rutas
oficiales de Material Icons (24×24, parseadas por el propio framework).

```java
Icon(Glyph.HEART, 24, RED)
IconBtn(Glyph.BACK, Navigator::pop)
Fab(Glyph.EDIT, this::compose)
```

Cualquier hueco de icono acepta también un recurso `int` (tu `R.drawable`):
`Icon(R.drawable.ic_mi_icono)`. Si pasas glyph, manda el glyph. `IconInCircle`
pinta el icono dentro de un círculo de color (útil para avatares de acción).

---

## 12. Navegación

```java
Navigator.push(new DetailScreen(id));   // apila (onHidden de la anterior)
Navigator.pop();                        // desapila (onHidden+onUnmount, onShown de la que vuelve)
Navigator.replace(new HomeScreen());    // sustituye la cima
Navigator.popToRoot();                  // vacía hasta la raíz
Navigator.activity();                   // la Activity del host (para Feedback, Store...)
```

- El botón atrás del sistema equivale a `pop()`; en la raíz, sale de la app.
- La pantalla bajo la cima no repinta (su callback de rebuild es no-op si no
  es la cima), pero sus `State` siguen vivos: al hacer `pop` verás el estado
  tal cual quedó, sin perder nada.
- **Truco para probar pantallas sin tocar**: muchas apps aceptan un extra
  de intent para elegir la raíz, p. ej.:
  `adb shell am start -n com.example.mi_app/.MainActivity --es screen search`.
  Es un patrón de *tu* `MainActivity`, no magia del framework: en `rootScreen()`
  lee `getIntent().getStringExtra("screen")` y devuelve la pantalla que pidas.

### Pestañas (`Tabs` / `BottomNav` / `TopTabs`)

```java
private final State<Integer> tab = State.of(0);
private final FeedScreen feed = new FeedScreen();       // instancias estables

Tab(Glyph.HOME, "Inicio", () -> feed),
Tab(Glyph.SEARCH, "Buscar", () -> search),
```

- El renderer memoiza además las instancias por pestaña (etiqueta+icono),
  monta cada pantalla **una sola vez** y solo repinta la visible.
- En cambios de pestaña se llaman `onHidden`/`onShown` de las pantallas
  afectadas (ahí vive el ciclo de sensores/timers, §4.4).
- Limitación v0.1: se asume un único widget de pestañas visible por pantalla.

---

## 13. Estado, persistencia, red y sensores

### `State<T>`

```java
State.of(0)                 // crea (de T)
state.get()                 // lee
state.set(v)                // escribe; notifica solo si cambió (equals)
state.update(v -> v + 1)    // transforma
state.observe(runnable)     // suscribe  (hazlo en onMount)
state.unsubscribe(runnable) // desuscribe
```

Los listeners corren en el hilo que llama a `set()`; el host publica los
rebuilds al hilo UI. Puedes escribir estados desde cualquier hilo (red,
sensores) sin problemas.

### Persistencia ligera (`Store`)

`Store.open(activity, "mi_tienda")` devuelve estados respaldados en
`SharedPreferences`: al cambiar, se guardan solos; al abrir, parten del
valor guardado.

```java
Store store = Store.open(activity, "ajustes");
State<Boolean> notif = store.booleanState("notif", true);
State<Double> volume = store.doubleState("volumen", 70.0);
State<Integer> quality = store.intState("calidad", 1);
State<String> name = store.stringState("nombre", "");
State<List<String>> tags = store.stringListState("tags", List.of());
```

### WebSocket (cliente puro Java en `core`)

```java
import colibriui.core.net.WebSocket;

webSocket = WebSocket.connect("ws://127.0.0.1:8899/chat", new WebSocket.Listener() {
    @Override public void onOpen() { }
    @Override public void onMessage(String text) { appendChat(text); }
    @Override public void onError(Exception error) { startFallbackTicker(); }
});
webSocket.send("hola");
webSocket.close();            // idempotente
webSocket.isClosed();
```

Handshake completo RFC 6455 (incl. frames fragmentados y ping/pong). En
dispositivo, recuerda `adb reverse tcp:8899 tcp:8899` para que el móvil
alcance tu servidor local.

### Sensores (`Sensors`, módulo android)

```java
var heading = State.of(0.0);                       // rumbo en grados (0=Norte)
@Override public void onShown() {
    handle = Sensors.startHeading(activity, heading);   // suavizado por camino corto
}
@Override public void onHidden() { handle.close(); }    // desregistra el listener
```

Pinta el rumbo con `Compass(heading)` y **no** observes `heading` para
rebuild (§4.3, punto 2).

### Feedback (`colibriui.android.Feedback`)

```java
Feedback.toast(activity, "Guardado");
Feedback.snackbar(activity, "Mensaje");
Feedback.snackbarSuccess(activity, "Listo");
Feedback.snackbarError(activity, "Algo falló");
Feedback.snackbarInfo(activity, "Atención");
Feedback.alert(activity, "Título", "Mensaje", () -> { /* confirmar */ });
Feedback.info(activity, "Título", "Mensaje");
Feedback.confirm(activity, "Salir", "¿Seguro?", () -> Navigator.pop(), null);
```

---

## 14. CLI de referencia (`colibri`, fat jar picocli)

| Comando | Qué hace |
|---|---|
| `create <nombre> [--org com.x] [--template t] [--min-sdk 24]` | Crea un proyecto (plantillas: `counter`, `blank`, `list`, `calculator`) |
| `init` | Inicializa un proyecto en el directorio actual |
| `build [--release]` | Compila el APK con el pipeline directo (sin Gradle) |
| `run` | Compila, instala y lanza en el dispositivo conectado |
| `dev` | Vigila cambios y recompila/reinstala/relanza (hot restart) |
| `devices` | Lista dispositivos adb |
| `logs` | Stream de logcat |
| `doctor` | Verifica JDK, Maven, SDK, build-tools y adb |
| `screenshot [-o archivo.png]` | Captura PNG del dispositivo |
| `clean` | Borra artefactos de build |
| `config` | Muestra la configuración efectiva (`colibri.yaml`) |
| `add <dependencia>` | Añade una dependencia del framework a `colibri.yaml` |

Salida del build: `app/build/outputs/colibri/app-debug.apk`.

### El pipeline (por qué no hay Gradle)

```
aapt2 link ─► javac ─► d8 ─► zipalign ─► apksigner → app-debug.apk
(recursos)    (tus fuentes + android-36 + libs/)  (dex)   (firma debug o release)
```

Los proyectos generados son carpetas planas: `colibri.yaml`, tus fuentes,
`AndroidManifest.xml`, `res/` y los jars del framework en `libs/`. Nada de
wrappers ni resolución de dependencias en tiempo de build de la app.

---

## 15. De la plantilla a una app real (recorrido tipo)

El repo no incluye apps de ejemplo versionadas (decisión del proyecto); las
plantillas de la CLI son el punto de partida:

```bash
java -jar cli/target/colibri-cli.jar create mi_red_social --org com.example --template list
cd mi_red_social
java -jar ../cli/target/colibri-cli.jar run
```

Una app social típica sobre esta guía se organiza así (es el esqueleto con el
que se construyó y probó un clon de X durante el desarrollo del framework):

- `MainActivity` — host + tema + deep-links de prueba opcionales (§12).
- `HomeScreen` — barra superior propia + `BottomNav` con las pantallas de
  pestaña guardadas **en campos** (§12).
- Un `Timeline` (o tu modelo) con el `State<List<...>>` compartido entre
  feed, búsqueda, perfil y detalle; los toggles actualizan la lista y la UI
  se repinta sola (§7, §13).
- Una fila reutilizable (`PostRow`) construida una vez y reutilizada en
  todas las listas, con callbacks `onOpen/onLike/...`.
- Pantallas hijas con `Navigator.push(...)` (detalle, chat, componer) y
  ciclo de vida para sensores/medios (§4.4).

Para construir e instalar cualquier proyecto así:

```bash
cd mi_red_social
java -jar ../cli/target/colibri-cli.jar build
java -jar ../cli/target/colibri-cli.jar run
```

---

## 16. Buenas prácticas y trampas conocidas

1. **Observa solo en `onMount`.** Observar dentro de `build()` acumula
   listeners en cada rebuild.
2. **Estados de alta frecuencia ≠ rebuild.** Sensores, cámara y contadores
   animados ya se repintan solos por dentro; observarlos para rebuild
   reconstruye todo el árbol en cada evento.
3. **`Expanded` solo hijo directo** de `Row`/`Column`.
4. **`Image` necesita tamaño**: sin `.style(...width(...).height(...))` su
   marco es el intrínseco (0 en placeholders). Con tamaño, recorta (crop).
5. **`Row` centra en vertical por defecto.** Para arriba: `.style(Style.empty().start())`.
   Para izquierda en una `Column`: lo mismo (`start()` = eje cruzado inicial).
6. **Comparte instancias de pantalla en pestañas** (campos de tu host de
   pestañas). No crees pantallas nuevas con `X::new` en cada build: que el
   renderer cachee por etiqueta no debe ser tu estrategia principal.
7. **Vídeos**: el mismo `Video(url)` en dos sitios = la misma instancia
   cacheada (se mueve, no se duplica). Si necesitas dos a la vez, usa URLs
   distintas o envuelve el nodo para que no se igualen.
8. **ECJ/VS Code**: si tras editar el módulo `android` el APK se rompe sin
   relación con tu cambio, recompila limpio:
   `mvn -pl android -am clean install` y recopia el jar a `libs/`.
9. **Instalación rechazada en Xiaomi/marcas agresivas**
   (`INSTALL_FAILED_USER_RESTRICTED`): aprueba la instalación en el propio
   teléfono y reintenta; la app no está rota.
10. **Registra el tema antes de `super.onCreate`** o tu `AppTheme` no mandará
    (se usará el tema por defecto / dark automático del sistema).

---

## 17. Resolución de problemas

| Síntoma | Causa probable / arreglo |
|---|---|
| "SDK no encontrado" al compilar | Define `ANDROID_HOME` o pasa `-Dandroid.jar=/ruta/android.jar` a Maven; corre `doctor` |
| `INSTALL_FAILED_USER_RESTRICTED` | Aprueba en el dispositivo y reintenta el `install`/`run` |
| El `run` no ve el móvil | `adb devices` debe listarlo; activa depuración USB y acepta la huella RSA en el teléfono |
| Un control no se actualiza al tocarlo | Su `State` no está observado en `onMount` (o no es la pantalla visible: la guarda de rebuild lo ignora hasta que vuelva a ser cima/pestaña) |
| Una fila se ve centrada en vez de arriba | `Row` centra en vertical por defecto: `.style(Style.empty().start())` |
| Una imagen no se ve / sale pequeña | Dale `width`+`height` en el estilo (§9); revisa que la URL cargue (caché en `cacheDir/colibri_images`) |
| El vídeo se queda negro al hacer loop | Las URLs remotas re-bufferan al volver al inicio; el reproductor retiene el último frame, pero un servidor lento puede tardar — prueba la URL directamente |
| Capturas negras por adb | La pantalla suele estar bloqueada; despiértala en el dispositivo (el `svc power stayon` de shell puede fallar por permisos en MIUI) |
| Clases rotas tras tocar `android/` | Trampa ECJ incremental: `mvn -pl android -am clean install` (§16.8) |

---

## 18. Arquitectura del repositorio

| Módulo | Qué contiene | Depende de |
|---|---|---|
| `core` | Contrato `Component` sealed (99 nodos), `Style`, `State`, `Color`, `Glyph` (33 iconos oficiales Material), cliente WebSocket puro | — |
| `theme` | `Colors`, `StyleBuilders`, `Theme` (tokens sobreescribibles), `Themes` (registro + dark automático), tokens `Radius/Space/Gradients/Shadows` | core |
| `widgets` | Catálogo semántico `UI.*` (112 funciones: layout, texto, inputs, contenedores, media, charts premium) | core, theme |
| `android` | `AndroidHost` (pila + navegación + insets), `AndroidRenderer` exhaustivo, `Navigator`, `Feedback`, `Store`, `ImageLoader`, `VirtualListView` y vistas custom (cámara, vídeo, mapa, charts, brújula, partículas…) | core, theme |
| `cli` | CLI `colibri` (picocli, fat jar): scaffolding, pipeline sin Gradle, firma, doctor, dev, screenshot | — |
| `apps/` | (vacío a propósito: sin apps de ejemplo versionadas; las plantillas viven en la CLI) | — |

Documentación complementaria: [`diseno.md`](diseno.md) (decisiones y
arquitectura interna), [`widgets.md`](widgets.md) (catálogo detallado),
[`cli.md`](cli.md) (referencia de la CLI), [`../CHANGELOG.md`](../CHANGELOG.md).
