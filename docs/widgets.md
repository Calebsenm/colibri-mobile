# Catálogo completo de widgets — colibriUI

Manual de referencia: **firma**, descripción, ejemplo y mapeo al renderer. Todas las funciones son
estáticas en `colibriui.widgets.UI`; se importan con `import static colibriui.widgets.UI.*;` y devuelven
`Component`. Todo componente acepta `.style(...)`, `.padding(...)`, `.margin(...)`, `.onClick(...)`.

> Estado: ✅ implementado · 🟡 MVP/stub documentado (ver nota). El renderer es un `switch` exhaustivo
> sobre la jerarquía sealed: cada fila de abajo tiene su caso.

## 1. Texto semántico ✅

El texto nunca es genérico: cada función tiene un rol que hereda tamaño/peso/alineación del tema.

| Función | Firma | Tema | Renderer |
|---|---|---|---|
| `Display` | `Display(CharSequence)` / `Display(CharSequence, Color)` | `display()` 48sp bold center | TextView |
| `Heading` | `Heading(CharSequence)` / `(CharSequence, Color)` | `h1()` 28sp bold center | TextView |
| `Subheading` | `Subheading(CharSequence)` | `subhead()` 18sp bold | TextView |
| `Body` | `Body(CharSequence)` / `(CharSequence, Color)` | `body()` 16sp (color vía `.fg` en variante) | TextView |
| `Caption` | `Caption(CharSequence)` | `caption()` 12sp + `muted()` | TextView |
| `Label` | `Label(CharSequence)` | `label()` 16sp bold | TextView |

```java
Heading("Configuración")
Display(String.valueOf(count.get()), Colors.INDIGO)
Body("Mensaje de error", Colors.RED)
Caption("Actualizado hace 2 horas")
```

## 2. Layout ✅

| Función | Firma | Renderer |
|---|---|---|
| `Column` | `Column(Component...)` | LinearLayout VERTICAL |
| `Row` | `Row(Component...)` | LinearLayout HORIZONTAL |
| `Stack` | `Stack(Component...)` | FrameLayout (z-order = orden) |
| `Wrap` | `Wrap(Component...)` | FlowLayout propio: salta de línea al llegar al ancho |
| `Center` | `Center(Component)` | FrameLayout + Gravity.CENTER |
| `Align` | `Align(Component[, alignX, alignY[, widthFactor, heightFactor]])` | alinea un hijo por fracciones -1..1 (como Flutter) |
| `Positioned` | `Positioned(Component, left, top, right, bottom)` | ancla un hijo de `Stack` a bordes (dp; null = sin anclar) |
| `Expanded` | `Expanded(Component)` / `(Component, int flex)` | weight en el Row/Column padre |
| `Gap` | `Gap(double dp)` | View vacío dp×dp |
| `Divider` | `Divider()` | View 1dp #E0E0E0 |
| `Spacer` | `Spacer()` | View con weight 1 |

```java
Row(
    Expanded(Field("Buscar...")),
    Gap(8),
    IconBtn(Icons.SEARCH, this::search)
)
Row(Body("Izquierda"), Spacer(), Body("Derecha"))
```

## 3. Botones y acciones ✅

Patrón `Nombre(label, Runnable)`; la variante (color) está en el nombre, no en un parámetro.

| Función | Firma | Renderer |
|---|---|---|
| `Primary` | `(CharSequence, Runnable)` | Button fondo INDIGO, texto blanco |
| `Danger` | `(CharSequence, Runnable)` | Button fondo RED |
| `Success` | `(CharSequence, Runnable)` | Button fondo GREEN |
| `Ghost` | `(CharSequence, Runnable)` | Button transparente, texto INDIGO |
| `IconBtn` | `(int iconRes, Runnable)` | ImageButton transparente 48dp |
| `Fab` | `(int iconRes, Runnable)` | ImageButton circular 56dp |
| `Chip` | `(CharSequence)` / `(CharSequence, Runnable onClose)` | píldora token `chip()` + `×` opcional |

`action` puede ser `null` (sin listener). En `Stack`, coloca el `Fab` con el orden de dibujo
(último = encima); el posicionamiento fino por Gravity llega con Material (ver diseno.md §9).

## 4. Contenedores estructurales ✅

| Función | Firma | Renderer |
|---|---|---|
| `Screen` | `Screen(Component header, Component body)` | vertical: header + body weight 1 |
| `Header` | `Header(CharSequence title)` / `(title, leading, actions...)` | Toolbar nativa (token `header()`); leading a la izquierda y acciones a la derecha |
| `Card` | `Card(Component...)` | FrameLayout + fondo/radio/elevación token `card()` |
| `Item` | `Item(int icon, CharSequence title, CharSequence subtitle[, Runnable])` | fila icono + título/subtítulo |
| `ListTile` | `ListTile(leading, title, subtitle, trailing, onTap)` | compuesto: fila leading/título/trailing con tap en toda la fila |
| `Section` | `Section(CharSequence title, Component...)` | Column(Subheading + hijos) |
| `Badge` | `Badge(Component, CharSequence label)` | FrameLayout + insignia roja esquina |
| `Avatar` | `Avatar(int iconRes)` / `Avatar(CharSequence url)` | ImageView circular 48dp (url = asset local) |
| `Drawer` 🟡 | `Drawer(Component...)` | MVP: columna (sin gesto lateral) |

## 5. Listas y grids ✅/🟡

| Función | Firma | Estado |
|---|---|---|
| `List` | `List(Component...)` | ✅ ScrollView + columna (token `list()`) |
| `LazyList` / `Items` | `LazyList(List<T>, Function<T,Component>)` | ✅ virtualizada (`VirtualListView` propia dentro de ScrollView) |
| `Grid` | `Grid(int columns, Component...)` | ✅ filas de N columnas en ScrollView |
| `Scroll` | `Scroll(Component)` | ✅ ScrollView |
| `ScrollHorizontal` | `ScrollHorizontal(Component)` | ✅ HorizontalScrollView |
| `PullToRefresh` | `PullToRefresh(Component, Runnable)` | 🟡 renderiza el hijo (gesto = androidx, pendiente) |
| `EmptyState` | `(int icon, CharSequence title, CharSequence subtitle[, Component action])` | ✅ columna centrada |

```java
LazyList(users, user -> Item(Icons.PERSON, user.name(), user.email()))
```

## 6. Input ✅

| Función | Firma | Binding |
|---|---|---|
| `Field` | `(CharSequence placeholder[, State<String>])` | bidireccional con guardia anti-bucle |
| `Password` | `(CharSequence[, State<String>])` | enmascarado |
| `FieldNumber` | `(CharSequence[, State<String>])` | `TYPE_CLASS_NUMBER` |
| `TextArea` | `(CharSequence[, State<String>])` | multilínea (mín. 3) |
| `Check` / `Toggle` | `(CharSequence, State<Boolean>)` | CheckBox / Switch |
| `LabeledField` | `(label, placeholder, State<String>[, errorState])` | compuesto: etiqueta + campo + error en rojo |
| `CheckboxListTile` / `SwitchListTile` | `(label, subtitle, State<Boolean>)` | compuestos: fila táctil completa con el control a la derecha |
| `Slider` | `(double min, double max, State<Double>)` / `(+ double step, …)` | SeekBar |
| `Radio` | `(CharSequence, State<T>, T value)` | grupo por igualdad de valor |
| `RadioGroup` | `(List<String>, State<String>)` | compuesto: columna de `Radio` sobre el mismo estado |
| `Dropdown` | `(CharSequence, List<String>[, State<String>])` | Spinner |
| `DatePicker` / `TimePicker` | `(State<String>)` | diálogos nativos; guarda `yyyy-MM-dd` / `HH:mm` |
| `SearchBar` | `(CharSequence, Consumer<String>)` | EditText + debounce 300 ms; identidad estable por placeholder (el callback vigente se lee en cada render) |

## 7. Media ✅/🟡

| Función | Firma | Estado |
|---|---|---|
| `Image` | `Image(CharSequence url[, ImageFit fit])` | ✅ red (ImageLoader con caché memoria+disco) y assets; fit COVER/CONTAIN/FILL (defecto COVER) |
| `Icon` | `Icon(int iconRes)` / `(int, double sizeDp)` | ImageView (24dp por defecto) |
| `Svg` | `Svg(CharSequence asset)` | 🟡 placeholder textual (sin rasterizador aún) |
| `Video` | `Video(CharSequence url)` | ✅ reproductor propio (TextureView) en loop, sin controles del sistema; cacheado |

## 8. Feedback

| Función | Tipo | Estado |
|---|---|---|
| `Loading()` / `Loading(CharSequence)` | declarativo | ✅ ProgressBar + mensaje |
| `ProgressBar(double 0..1)` | declarativo | ✅ horizontal |
| `Feedback.toast(activity, msg)` | imperativo (`colibriui.android.Feedback`) | ✅ Toast nativo |
| `Feedback.snackbar(activity, msg)` | imperativo | ✅ overlay inferior 3 s |
| `Feedback.alert(activity, title, msg, onConfirm)` / `info(...)` | imperativo | ✅ AlertDialog |
| `BottomSheet` | `BottomSheet(State<Boolean> open, Component...)` | ✅ panel inferior con scrim (sin drag para cerrar aún) |
| `Dialog` | `Dialog(State<Boolean> open, title, content[, dismissible], actions...)` | ✅ diálogo centrado declarativo; tocar fuera cierra si es dismissible |

## 9. Modificadores universales ✅

Cualquier `Component` acepta (vía `Component`/`Style`): `.style(Style)`, `.padding(dp|h,v)`,
`.margin(dp|h,v)`, `.onClick(Runnable)`, `.longPress(Runnable)`, `.disabled([boolean])` y, dentro de un `Style`: `font/bold/italic/fg/bg/center/start/end/
align/pad/margin/round/size/width/height/opacity/elevation/border(w,c)`, componibles con `.merge(other)`.

```java
Body("Importante").style(Themes.current().danger().bold())
Card(...).padding(16).round(24)
Image("assets/logo.png").size(120, 120)
Card(...).onClick(this::openSettings)
```

Limitación MVP: `width`/`height`/`margin` de un estilo se pierden si un padre asigna `LayoutParams`
nuevos después (p. ej. el body de un `Screen`). Padding/fondo/texto no tienen este problema.

## 10. Navegación ✅

| Función | Efecto |
|---|---|
| `Navigator.push(Screen)` | apila una pantalla |
| `Navigator.pop()` → `boolean` | desapila (false si estás en la raíz) |
| `Navigator.replace(Screen)` | reemplaza la actual |
| `Navigator.popToRoot()` | vuelve a la raíz |
| `Navigator.current()` | pantalla en cima de la pila |
| `Tabs(selected, Tab...)` + `Tab(icon, label, Supplier<Screen>)` | bottom-nav: barra inferior + contenido del tab |
| `Drawer(...)` | menú lateral (MVP: columna) |

```java
Primary("Ver detalle", () -> Navigator.push(new DetailScreen(id)));
Tabs(tabState,
    Tab(Icons.CAMERA, "Fotos", FotosScreen::new),
    Tab(Icons.PERSON, "Perfil", PerfilScreen::new));
```

Las pantallas de cada tab se instancian una vez y reciben `onMount(rebuild)` con un callback que
refresca el contenido del tab seleccionado.

## Resumen

| Categoría | Widgets |
|---|---|
| Texto semántico | Display, Heading, Subheading, Body, Caption, Label (6) |
| Layout | Column, Row, Stack, Wrap, Center, Expanded, Gap, Divider, Spacer (9) |
| Botones | Primary, Danger, Success, Ghost, IconBtn, Fab, Chip (7) |
| Contenedores | Screen, Header, Card, Item, Section, Badge, Avatar, Drawer (8) |
| Listas | List, LazyList/Items, Grid, Scroll, PullToRefresh, EmptyState (6) |
| Input | Field, Password, FieldNumber, TextArea, Check, Toggle, Slider, Radio, Dropdown, DatePicker, TimePicker, SearchBar (12) |
| Media | Image, Icon, Svg, Video (4) |
| Feedback | Loading, ProgressBar + Feedback.toast/snackbar/alert/info (6) |
| Navegación | push, pop, replace, popToRoot, Tabs/Tab, Drawer (6) |
| **Total** | **~64 funciones** + 10 modificadores universales |

## Principios del catálogo

1. Cada widget es una función estática, nunca un constructor.
2. La semántica está en el nombre (`Danger` ≠ "botón rojo": es "acción destructiva").
3. El color es variante de la función, no parámetro.
4. El estilo por defecto vive en el tema; `.style(...)` lo sobreescribe localmente.
5. Los estructurales aceptan `Component...` varargs.
6. Los imperativos (`Feedback.*`) se llaman desde lógica, no van en el árbol.
7. Todo es `Component`: todo acepta los modificadores universales.

## Catálogo premium ("lindo") ✅

Tokens de diseño en `colibriui.theme`: `Radius` (XS4/SM8/MD12/LG16/XL24/FULL), `Space` (regla del 4: 4…48),
`ElevationScale` (0,1,2,4,8,16), `Gradients` (SUNSET/OCEAN/NIGHT/AURORA/PEACH/MINT, 2 stops) y
`Shadows` (SOFT/MEDIUM/STRONG/GLOW; se aproximan con elevación blur/2 — Android no expone blur directo).

| Grupo | Widgets |
|---|---|
| Badges | `Pill(label[,color])`, `Tag` (alias de `Chip` con cierre), `StatusDot(color[,label])`, `Trend(text)` (▲/▼ por signo), `Badge` (existente) |
| Cards | `Card` (radio LG + sombra SOFT por defecto), `ElevatedCard`, `GradientCard([gradient,]...)`, `ImageCard`, `ProfileCard`, `StatCard`, `PricingCard(...,highlighted)`, `NotificationCard` |
| Datos | `ProgressRing(p[,size])` (vista custom, arco redondeado), `Rating`/`RatingInput(State)`, `Sparkline(values[,color,height])` (Canvas), `Stat(label,value[,trend])`, `Timeline(Step...)`, `Stepper(current,total[,labels])` |
| Estructura | `Accordion(title,content[,State])` (chevron animado), `Segmented(options,State)`, `ChipGroup(options,State<String>)`, `Hero(header,body[,h])`, `ErrorState`, `EmptyState` pulido (icono 80dp al 30%) |
| Media | `IconInCircle`, `ImageRounded(url,radius,height)` (clip por outline), `VideoThumbnail`, `Avatar(url,size)`, `AvatarWithLabel` |
| Input | aspect pulido común (radio SM, fondo `#F9F9F9`, borde que se tiñe al enfocar), `FieldIcon`, `FieldPassword` (barra de fortaleza), `FieldOTP(n,State)`, `SearchBar` pill |
| Feedback | `Skeleton`/`SkeletonCard` (shimmer), `LoadingOverlay(content,State)`, `Feedback.snackbarSuccess/Error/Info`, `Feedback.confirm(...)` |
| Navegación | `BottomNav`/`TopTabs` (pill en el activo, barra con fondo blanco y elevación) |
| Animación | Modificadores en cualquier componente: `.fadeIn()`, `.slideUp()`, `.scaleIn()`, `.press()`, `.shimmer()`, `.ripple(color)`; `AnimatedVisibility`, `AnimatedCrossfade` |

**Tema oscuro automático**: `Theme.dark()` + `Themes.setAuto(...)` — `AndroidHost` lo aplica si el
sistema está en modo noche y la app no registró tema propio con `Themes.set(...)`.

Ver demo completa en `examples/showcase/` (dashboard: gradiente, stats, segmented, anillo, timeline,
sparkline, acordeón, rating, skeleton y BottomNav).

## Pendiente en el catálogo

Iconos propios más allá de `android.R.drawable` · imágenes de red · SVG real · tema oscuro
automático (`Theme` oscuro + `Themes.set`) · accesibilidad (`contentDescription`) · strings
internacionalizados (`@string/...`) · listas con header/footer · layout responsivo ·
animaciones (`.animate()` / widgets animados) · BottomSheet/Dialog/FAB con Material.
