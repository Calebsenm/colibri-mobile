# Changelog

Todas las novedades notables de colibriUI se documentan aquí.

## Sin publicar

### Correcciones
- **Teclado/foco al teclear**: los cambios que nacen dentro de un `EditText`
  (campos enlazados a `State`, OTP y el callback de `SearchBar`) se tratan como
  eco: el `State` se actualiza al instante, pero el repintado se difiere para
  que Android no cierre el teclado en cada tecla. Los rebuilds legítimos con
  el teclado abierto capturan foco/selección y los restauran tras el layout
  (`SHOW_FORCED` solo si el teclado estaba abierto), también dentro de pestañas.
- **`SearchBar` estable entre rebuilds**: su igualdad excluye el `Consumer`
  (se recrea en cada `build()`), así que la vista conserva foco y texto y el
  debounce invoca siempre el callback vigente.
- `cachedView` ya no roba una vista reclamada en el mismo pase de render;
  `bindText` preserva la selección ante valores externos y el observer del OTP
  no avanza el foco durante sincronizaciones programáticas.

## 0.1.0

Primer release. Framework declarativo en Java para Android, sin Gradle.

### Núcleo
- Contrato `Component` sealed (99 nodos), `Style` inmutable, `State` reactivo.
- `Screen` con ciclo de vida: `onMount` / `onShown` / `onHidden` / `onUnmount`.
- Navegación por pila (`Navigator`) y pestañas estables con guardas de repintado
  por pantalla visible (nada de rebuilds espurios entre pestañas/pantallas).
- Tema sobreescribible por tokens (`Theme`) con modo oscuro automático.
- 33 iconos Material oficiales vectoriales (`Glyph`), conviviendo con `R.drawable`.

### Widgets (112 funciones `UI.*`)
- Layouts: `Column`, `Row`, `Stack`, `Wrap` (flujo real), `Center`, `Align`,
  `Positioned`, `Expanded`, `Spacer`, `Scroll`, `ScrollHorizontal`, `LazyList`
  virtualizada, `Grid`.
- Inputs ligados a `State`: campos, slider, switch, checkbox, radio (+`RadioGroup`),
  segmented, dropdown, pickers, OTP, rating, `LabeledField`, variantes `*ListTile`.
- Contenedores: `Screen`/`Header` (con leading y acciones), `Card`, `BottomSheet`,
  `Dialog` declarativo, `Accordion`, `Hero`, `Badge`, `Pill`, `Avatar` (red con
  placeholder), `ProfileCard`, `StatCard`, `PricingCard`, `NotificationCard`.
- Media: `Image` con `ImageFit` (COVER/CONTAIN/FILL), cámara Camera2 (preview
  derecha sin deformar, flash, captura, detección de rostros), vídeo en loop
  sobre `TextureView` con pausa por ciclo de vida, `Waveform`, `Particles`.
- Datos: `BarChart`, `PieChart`, `Sparkline`, `ProgressRing`, `RollingCounter`,
  mapa estilizado con pins, brújula por sensores.
- Modificadores universales: `.style()`, `.padding()`, `.margin()`, `.onClick()`,
  `.longPress()`, `.disabled()`, `.contentDescription()` y micro-animaciones.

### Plataforma y CLI
- Persistencia ligera (`Store`: estados respaldados en SharedPreferences).
- Cliente WebSocket puro (RFC 6455) en `core`.
- Feedback imperativo: toast, snackbars, alertas y confirmaciones.
- CLI `colibri`: `create` (plantillas counter/blank/list/calculator), `init`,
  `build [--release]`, `run`, `dev`, `doctor`, `devices`, `logs`, `screenshot`,
  `config`, `add`, `clean`. Pipeline directo `aapt2 → javac → d8 → zipalign →
  apksigner`, firma release por keystore + contraseñas por entorno.
- Sin dependencias androidx: el módulo `android` compila solo contra `android.jar`.

### Verificado en dispositivo real
- App de estrés tipo live-streaming: 12/12 pantallas sin crashes.
- Reproductor de vídeo: 0 frames negros en loop (antes ~2 s de negro por ciclo).
- Lista virtualizada: altura real medida (antes clavada en la estimación inicial).
- Cámara: preview derecha sin deformar y detección de rostros alineada.

### Pendiente
- Reconciliación fina (hoy: rebuild total con caché de vistas caras).
- Tests instrumentados en dispositivo (el renderer no tiene tests JVM).
- Salida AAB, publicación en Maven Central, pull-to-refresh real.
- Streaming RTMP/WebRTC, Google Maps y push reales (hoy simulados/estilizados).
