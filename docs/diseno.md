# Diseño completo del framework — colibriUI

Documento de diseño implementado en el repo. Cubre las capas `core`, `theme`, `widgets` y `android`,
las correcciones aplicadas respecto al borrador original, y lo que queda para siguientes iteraciones.

## 1. Estructura del repositorio

```
colibryUI/
├── pom.xml                       # padre Maven (groupId colibriui, Java 21)
├── core/                         # núcleo sin Android
│   └── src/main/java/
│       ├── module-info.java      # módulo colibriui.core (necesario para sealed cross-package)
│       └── colibriui/core/
│           ├── Component.java    # sealed interface raíz
│           ├── Style.java        # record inmutable con builders fluidos
│           ├── State.java        # observable reactivo
│           ├── Color.java        # RGBA propio (no java.awt: no existe en Android)
│           ├── Padding.java / Alignment.java / Screen.java
│           └── nodes/            # records de nodos por categoría
│               ├── layout/ text/ buttons/ containers/ input/ media/ feedback/
│               ├── StyledNode.java / ClickableNode.java
├── theme/                        # Theme (clase con métodos), Themes (registro), StyleBuilders, Colors
├── widgets/                      # UI.java (catálogo semántico estático)
├── android/                      # AndroidRenderer, AndroidHost, Navigator, Feedback, Icons, StyleApplier
├── cli/                          # CLI `colibri` + pipeline directo de build
├── examples/
│   ├── calculadora/              # Calculator (lógica) + HomeScreen (UI) + AppTheme
│   └── showcase/                 # dashboard premium (gradientes, anillo, timeline, sparkline…)
└── docs/                         # esta documentación
```

## 2. Núcleo (`core`)

### 2.1 `Component` — sealed

Todo elemento de UI es un `Component`. La jerarquía es cerrada (sealed interface con `permits`
explícito) → el `switch` del renderer es **exhaustivo sin `default`**: añadir un nodo sin su caso
en el renderer es error de compilación.

Métodos por defecto en la interfaz raíz (valen para **todo** componente):

- `style(Style)` → envuelve en `StyledNode`
- `padding(all)` / `padding(h, v)`, `margin(all)` → atajos sobre `Style`
- `onClick(Runnable)` → envuelve en `ClickableNode`

> **Corrección de capas:** en el borrador, `padding()` usaba `StyleBuilders`, que vive en el módulo
> `theme` (core no puede depender de theme). En la implementación, core construye el estilo con
> `Style.empty().pad(...)` directamente.

### 2.2 `Style` — record inmutable

Campos nullable (solo se aplica lo definido): `fontSize, isBold, isItalic, color, align, padding,
margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor`.
Builders fluidos: `font()`, `bold()`, `fg()`, `bg()`, `center()`, `pad()`, `round()`, `size()`,
`border()`, `elevation()`… Cada uno devuelve una nueva instancia.

- **`merge(Style)`**: fusiona otro estilo encima (gana lo no-nulo). Útil para componer tokens.
- Los componentes se llaman `isBold`/`isItalic` para que los builders `bold()`/`italic()` no choquen
  con los accessors del record (Java lo prohíbe: fue error de compilación real).

### 2.3 `State<T>` — observable reactivo

`State.of(initial)`, `get()`, `set()`, `update(fn)`, `observe(Runnable)`, `unsubscribe(Runnable)`.
Si el valor no cambia (equals), no notifica. La lista de listeners es `CopyOnWriteArrayList`:
segura ante suscripciones concurrentes. Las notificaciones corren en el hilo que llama a `set()`;
`AndroidHost.rebuild()` salta al hilo UI si hace falta.

### 2.4 Nodos

Records inmutables por categoría, con copia defensiva (`List.copyOf`) en los contenedores y
validación de nulos en textos. Total: **58 tipos permitidos** en el sealed (ver catálogo en
`docs/widgets.md`). `Tab` es un record auxiliar (no es `Component`) para `TabsNode`.

## 3. Tema (`theme`)

### 3.1 `Theme` — corrección importante

En el borrador, `Theme` era una interfaz con constantes (`Style H1 = ...`) y el ejemplo hacía
`@Override Style H1` en la subinterfaz de la app. **Eso no compila en Java**: los campos de una
interfaz no se sobreescriben, y accederlos vía tipo ignora cualquier "override".

Solución implementada: `Theme` es una **clase** cuyos tokens son **métodos sobreescribibles**
(`display()`, `h1()`, `subhead()`, `body()`, `caption()`, `label()`, `primary()`, `danger()`,
`success()`, `muted()`, `screen()`, `card()`, `header()`, `content()`, `item()`, `list()`, `chip()`),
más una instancia `Theme.DEFAULT`. La app registra el suyo con `Themes.set(new AppTheme())` en
`MainActivity.onCreate` **antes** de `super.onCreate(b)`, y los widgets leen `Themes.current()`
al construirse. `.style(...)` sobre un componente reemplaza el token localmente.

### 3.2 `StyleBuilders` y `Colors`

Atajos estáticos (`font(size[, bold[, align]])`, `fg`, `bg`, `pad`, `round`) y paleta con nombre
(`INDIGO`, `INDIGO_DARK`, `RED`, `GREEN`, `AMBER`, `GRAY`, `GRAY_LIGHT`, `GRAY_DARK`, `WHITE`,
`BLACK`, `TRANSPARENT`) sobre el `Color` propio de core.

## 4. Widgets (`widgets/UI.java`)

Todas son **funciones estáticas** que devuelven `Component`; el usuario solo importa
`static colibriui.widgets.UI.*`. El estilo por defecto de cada widget semántico viene del tema
activo. Catálogo completo (firmas, ejemplos y mapeo al renderer) en [`docs/widgets.md`](widgets.md).

`Icons` vive en el módulo `android` (`colibriui.android.Icons`): mapea nombres a drawables del
framework (`android.R.drawable.*`), porque el módulo `widgets` es Java puro y no puede ver
`android.R`. Cualquier API que acepta `int iconRes` acepta igualmente tu propio `R.drawable.*`.

## 5. Renderizador (`android/AndroidRenderer.java`)

`switch` exhaustivo de pattern matching sobre `Component` → `View` nativa:

- `StyledNode` → renderiza el hijo y aplica el estilo con `StyleApplier`.
- `ClickableNode` → `setOnClickListener` sobre la vista del hijo.
- Layout: `Column`/`Row` = `LinearLayout`, `Stack` = `FrameLayout`, `Center` = `FrameLayout+Gravity`.
  `Row`/`Column` tratan `Expanded`/`Spacer` asignando los `LayoutParams` correctos según orientación
  (incluyendo el caso `Expanded(...).style(...)`, desenvolviendo el `StyledNode`).
- Texto: `TextView` con tamaño/peso/color por tipo (el estilo del tema puede sobreescribir vía `StyledNode`).
- Botones: `Button` coloreado por variante; `Ghost` transparente; `IconBtn`/`Fab` = `ImageButton`
  (FAB como círculo `GradientDrawable`). `Chip` = píldora con `×` opcional.
- Contenedores: `Screen` = vertical con header + body `weight=1`; `Header` = `Toolbar` nativa;
  `Card` = `FrameLayout` con fondo redondeado/elevación del token; `Item` = fila icono+textos;
  `List`/`Grid`/`Scroll` = `ScrollView` (MVP); `Section`, `Badge`, `Avatar`, `Drawer`, `EmptyState`, `Tabs`
  (barra inferior que intercambia el contenido de la pantalla del tab, con su propio `Screen`).
- Input: `EditText` (con variantes password/número/multilínea), binding bidireccional con guardia
  anti-bucle para `Field(state)`; `CheckBox`/`Switch`/`RadioButton`/`SeekBar`/`Spinner` enlazados a
  `State`; `DatePicker`/`TimePicker` abren los diálogos nativos y guardan ISO/`HH:mm` en el estado;
  `SearchBar` con debounce de 300 ms e identidad estable por placeholder (el `Consumer` no forma
  parte de la igualdad del nodo). Teclear no debe reconstruir el árbol dentro del commit del IME:
  el renderer marca los cambios nacidos en el propio `EditText` como eco y el host difiere ese
  repintado; en rebuilds legítimos restaura foco/selección (y el teclado, solo si estaba abierto)
  tras el layout, también en la ruta de pestañas.
- Media: `Image` carga assets locales y URLs con el `ImageLoader` propio (caché en memoria + disco,
  `ImageFit`). `Icon` = `ImageView`. `Svg` = placeholder textual (MVP). `Video` = reproductor propio
  sobre `TextureView` en loop, sin controles del sistema.
- Feedback declarativo: `Loading` (spinner + mensaje), `ProgressBar`. `PullToRefresh` renderiza el hijo (MVP).
- `StyleApplier`: padding, fondo/radio/borde (`GradientDrawable`), texto (tamaño en DIP, typeface
  conservando lo no definido, color, gravedad/justificado API 26+), tamaño/margen vía `LayoutParams`,
  opacidad y elevación. Limitación MVP: si un padre asigna `LayoutParams` nuevos después, `width`/
  `height`/`margin` del estilo se pierden (padding/fondo/texto no sufren esto).

**Sin dependencias androidx en el MVP** (solo `android.*` del framework): así el módulo `android`
compila contra `android.jar` directamente, sin AARs. Material (`MaterialToolbar`, `MaterialCardView`,
`FloatingActionButton`) y RecyclerView quedan como evolución natural.

## 6. Host, pantallas y navegación

- **`Screen`** (en core): objeto con estado propio; `build()` devuelve su árbol y `onMount(rebuild)`
  registra sus `State`. No es una Activity.
- **`AndroidHost`** (en android): única `Activity`, un `FrameLayout` raíz que se vacía y reconstruye
  en cada `rebuild()` (MVP: rebuild total; reconciliación = siguiente iteración). Mantiene la pila:
  `rootScreen()` para el modo con Screens, o `build()` directo para pantallas de un solo uso.
  `onBackPressed()` desapila si hay más de una pantalla.
- **`Navigator`**: fachada estática sobre el host activo — `push(Screen)`, `pop()`, `replace(Screen)`,
  `popToRoot()`, `current()`. (El diseño original contemplaba FragmentTransaction; la pila de
  componentes del host es más simple y suficiente para el MVP.)

Uso típico:

```java
public final class HomeScreen extends Screen {
    private final State<Integer> count = State.of(0);

    @Override public void onMount(Runnable rebuild) { count.observe(rebuild); }

    @Override public Component build() {
        return Screen(
            Header("Mi App"),
            Column(
                Heading("Contador"),
                Display(String.valueOf(count.get()), Colors.INDIGO),
                Row(
                    Danger("−", () -> count.update(n -> n - 1)),
                    Gap(16),
                    Success("+", () -> count.update(n -> n + 1))
                ),
                Gap(24),
                Divider(),
                Card(
                    Subheading("Ajustes"),
                    Toggle("Notificaciones", notifications),
                    Field("Buscar..."),
                    Primary("Guardar", this::save)
                ),
                Gap(24),
                List(
                    Item(Icons.PERSON, "Perfil", "Ver tu cuenta"),
                    Item(Icons.SETTINGS, "Ajustes", "Preferencias"),
                    Item(Icons.HELP, "Ayuda", "Soporte")
                )
            ).style(Themes.current().content())
        );
    }
}
```

**Resultado visual:** toolbar índigo, título, número grande, dos botones rojo/verde, card de ajustes
y lista de items. Cero `findViewById`, cero `setText`, cero `setOnClickListener`, cero `new`.

## 7. Feedback imperativo

`colibriui.android.Feedback` (se llama desde lógica, no va en el árbol):

- `Feedback.toast(activity, msg)`
- `Feedback.snackbar(activity, msg)` — overlay inferior propio que se retira a los 3 s
- `Feedback.alert(activity, title, msg, onConfirm)` / `Feedback.info(...)` — `AlertDialog` del framework

## 8. Build del framework y de las apps

- **Framework**: Maven multi-módulo (Java 21). `mvn install` deja los jars en `~/.m2`.
  El módulo `android` compila contra `android.jar` (system scope): detecta `ANDROID_HOME`/
  `ANDROID_SDK_ROOT` (plataforma 36) o la ruta por defecto de Windows; forzable con
  `-Dandroid.jar=<ruta>`.
- **Apps**: pipeline directo implementado en la CLI (ver `docs/cli.md`): `aapt2 → javac → d8 →
  zipalign → apksigner`. Sin Gradle. Decisión tomada: **no** depender de Gradle resuelve la duda
  abierta del diseño (la contrapartida: firma release real y AAB quedan para después).

> ⚠️ **Trampa conocida (builds incrementales contaminados):** si un IDE con compilador ECJ (VS Code Java) vigila el workspace, puede escribir clases rotas (`Unresolved compilation problems`) en `android/target/classes` que luego Maven empaqueta tal cual en el jar y la app crashea al abrir. Síntoma: `java.lang.Error: Unresolved compilation problems` en `AndroidHost`/`AndroidRenderer`. Solución: `mvn -pl android -am clean install` (build limpio) y verificar el jar antes de copiarlo a `libs/` de una app.

## 9. Qué queda por definir (siguiente iteración)

| Tema | Estado / plan |
|---|---|
| **Reconciliación** | MVP: rebuild total de árbol. Siguiente: SlotTable + diffing por posición. |
| **Hot reload** | Realista: rebuild + `adb install -r` rápido vía `colibri run`. |
| **Navegación** | ✅ MVP implementado (`Navigator` + pila en el host + `Tabs`). Falta: transiciones/deep links. |
| **Imágenes** | ✅ Loader propio con caché memoria+disco y `ImageFit` (COVER/CONTAIN/FILL). |
| **Listas grandes** | `LazyList` virtualizada ✅; `Grid` sigue simple (sin virtualizar). |
| **Material** | Sustituir Card/Toolbar/FAB por Material Components cuando el backend incorpore androidx. |
| **Accesibilidad** | `contentDescription` ✅ en los widgets; touch targets 48dp (ya en IconBtn). |
| **Firma release / AAB** | Release firmada vía `build.signing` (keystore + contraseñas por entorno) ✅; salida AAB pendiente. |
| **Publicación** | Maven Central + instalación de la CLI (`curl | bash`, scoop/brew) cuando haya dominio/CI. |
| **Edge-to-edge / insets** | ✅ `AndroidHost` aplica los insets de status bar arriba y navegación/teclado abajo como padding del raíz (API 30+ con clase aislada + fallback pre-30), y sigue la apertura/cierre del IME para vaciar repintados diferidos por eco de tecleo. |
| **`Expanded` en Row** | Bug cazado por la calculadora de ejemplo y corregido: con alto `MATCH_PARENT` las filas de puros `Expanded` colapsaban a la altura del `Gap` (teclas de 10dp). Ahora `Expanded` en Row usa alto `WRAP_CONTENT`. |

## Reglas de oro

1. Una función = un componente semántico. Si no tiene nombre propio, es genérico.
2. El color es variante, no parámetro: `Danger(...)`, `Success(...)`.
3. Los estilos se nombran y viven en el tema. Si lo escribes dos veces, va al tema.
4. Números mágicos no: `Gap(16)`, no `SizedBox(16, 0)`.
5. La lógica se extrae a métodos: `this::save`, no lambdas inline complejas.
6. Todo componente acepta `style()`/`padding()`/`onClick()`.
