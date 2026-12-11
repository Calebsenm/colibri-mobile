package colibriui.widgets;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import colibriui.core.Color;
import colibriui.core.Component;
import colibriui.core.Glyph;
import colibriui.core.Gradient;
import colibriui.core.Screen;
import colibriui.core.State;
import colibriui.core.nodes.AnimatedCrossfadeNode;
import colibriui.core.nodes.AnimatedVisibilityNode;
import colibriui.core.nodes.buttons.ChipNode;
import colibriui.core.nodes.buttons.DangerButtonNode;
import colibriui.core.nodes.buttons.FabNode;
import colibriui.core.nodes.buttons.GhostButtonNode;
import colibriui.core.nodes.buttons.FabExtendedNode;
import colibriui.core.nodes.buttons.IconButtonNode;
import colibriui.core.nodes.buttons.PillNode;
import colibriui.core.nodes.buttons.TrendNode;
import colibriui.core.nodes.buttons.PrimaryButtonNode;
import colibriui.core.nodes.buttons.SuccessButtonNode;
import colibriui.core.nodes.containers.AccordionNode;
import colibriui.core.nodes.containers.AvatarNode;
import colibriui.core.nodes.containers.BottomSheetNode;
import colibriui.core.nodes.containers.BreadcrumbNode;
import colibriui.core.nodes.containers.DrawerHeaderNode;
import colibriui.core.nodes.containers.ErrorStateNode;
import colibriui.core.nodes.containers.GradientCardNode;
import colibriui.core.nodes.containers.HeroNode;
import colibriui.core.nodes.containers.SegmentedNode;
import colibriui.core.nodes.containers.StatusDotNode;
import colibriui.core.nodes.containers.BadgeNode;
import colibriui.core.nodes.containers.CardNode;
import colibriui.core.nodes.containers.DrawerNode;
import colibriui.core.nodes.containers.EmptyStateNode;
import colibriui.core.nodes.containers.GridNode;
import colibriui.core.nodes.containers.HeaderNode;
import colibriui.core.nodes.containers.ItemNode;
import colibriui.core.nodes.containers.LazyListNode;
import colibriui.core.nodes.containers.ListNode;
import colibriui.core.nodes.containers.ScreenNode;
import colibriui.core.nodes.containers.ScrollHorizontalNode;
import colibriui.core.nodes.containers.ScrollNode;
import colibriui.core.nodes.containers.SectionNode;
import colibriui.core.nodes.containers.Tab;
import colibriui.core.nodes.containers.TabsNode;
import colibriui.core.nodes.feedback.DialogNode;
import colibriui.core.nodes.feedback.LoadingNode;
import colibriui.core.nodes.feedback.LoadingOverlayNode;
import colibriui.core.nodes.feedback.ProgressRingNode;
import colibriui.core.nodes.feedback.RatingInputNode;
import colibriui.core.nodes.feedback.RatingNode;
import colibriui.core.nodes.feedback.SkeletonNode;
import colibriui.core.nodes.feedback.BarChartNode;
import colibriui.core.nodes.feedback.CompassNode;
import colibriui.core.nodes.feedback.ParticlesNode;
import colibriui.core.nodes.feedback.PieChartNode;
import colibriui.core.nodes.feedback.RollingCounterNode;
import colibriui.core.nodes.feedback.SparklineNode;
import colibriui.core.nodes.feedback.WaveformNode;
import colibriui.core.nodes.feedback.ProgressBarNode;
import colibriui.core.nodes.feedback.PullToRefreshNode;
import colibriui.core.nodes.input.CheckNode;
import colibriui.core.nodes.input.DatePickerNode;
import colibriui.core.nodes.input.DropdownNode;
import colibriui.core.nodes.input.FieldIconNode;
import colibriui.core.nodes.input.FieldNode;
import colibriui.core.nodes.input.FieldOTPNode;
import colibriui.core.nodes.input.FieldNumberNode;
import colibriui.core.nodes.input.PasswordNode;
import colibriui.core.nodes.input.RadioNode;
import colibriui.core.nodes.input.SearchBarNode;
import colibriui.core.nodes.input.SliderNode;
import colibriui.core.nodes.input.TextAreaNode;
import colibriui.core.nodes.input.TimePickerNode;
import colibriui.core.nodes.input.ToggleNode;
import colibriui.core.nodes.layout.AlignNode;
import colibriui.core.nodes.layout.CenterNode;
import colibriui.core.nodes.layout.PositionedNode;
import colibriui.core.nodes.layout.ColumnNode;
import colibriui.core.nodes.layout.DividerNode;
import colibriui.core.nodes.layout.ExpandedNode;
import colibriui.core.nodes.layout.GapNode;
import colibriui.core.nodes.layout.RowNode;
import colibriui.core.nodes.layout.SpacerNode;
import colibriui.core.nodes.layout.StackNode;
import colibriui.core.nodes.layout.WrapNode;
import colibriui.core.nodes.media.CameraPreviewNode;
import colibriui.core.nodes.media.IconInCircleNode;
import colibriui.core.nodes.media.MapNode;
import colibriui.core.nodes.media.MapPin;
import colibriui.core.nodes.media.IconNode;
import colibriui.core.nodes.media.ImageRoundedNode;
import colibriui.core.nodes.media.VideoThumbnailNode;
import colibriui.core.nodes.media.ImageFit;
import colibriui.core.nodes.media.ImageNode;
import colibriui.core.nodes.media.SvgNode;
import colibriui.core.nodes.media.VideoNode;
import colibriui.core.nodes.text.BodyNode;
import colibriui.core.nodes.text.CaptionNode;
import colibriui.core.nodes.text.DisplayNode;
import colibriui.core.nodes.text.HeadingNode;
import colibriui.core.nodes.text.LabelNode;
import colibriui.core.nodes.text.SubheadingNode;
import colibriui.theme.Colors;
import colibriui.theme.Gradients;
import colibriui.theme.Radius;
import colibriui.theme.Shadows;
import colibriui.theme.Space;
import colibriui.theme.StyleBuilders;
import colibriui.theme.Themes;

/**
 * Catalogo semantico de colibriUI. Todas son funciones estaticas:
 * el desarrollador importa {@code static colibriui.widgets.UI.*} y escribe
 * {@code Heading("Hola")}, nunca {@code new HeadingNode(...)}.
 *
 * <p>Reglas de oro: el color es variante (Danger/Success), no parametro;
 * el estilo por defecto vive en el {@link colibriui.theme.Theme} activo
 * (ver {@link Themes}); todo devuelve {@link Component} y acepta
 * {@code .style(...)} / {@code .padding(...)} / {@code .onClick(...)}.
 */
public final class UI {
    private UI() {}

    // ===================== TEXTO SEMANTICO =====================
    public static Component Display(CharSequence text) {
        return new DisplayNode(text.toString(), null).style(Themes.current().display());
    }
    public static Component Display(CharSequence text, Color color) {
        return new DisplayNode(text.toString(), color).style(Themes.current().display());
    }
    public static Component Heading(CharSequence text) {
        return new HeadingNode(text.toString(), null).style(Themes.current().h1());
    }
    public static Component Heading(CharSequence text, Color color) {
        return new HeadingNode(text.toString(), color).style(Themes.current().h1());
    }
    public static Component Subheading(CharSequence text) {
        return new SubheadingNode(text.toString()).style(Themes.current().subhead());
    }
    public static Component Body(CharSequence text) {
        return new BodyNode(text.toString()).style(Themes.current().body());
    }
    public static Component Body(CharSequence text, Color color) {
        return new BodyNode(text.toString()).style(Themes.current().body().fg(color));
    }
    public static Component Caption(CharSequence text) {
        return new CaptionNode(text.toString()).style(Themes.current().caption().merge(Themes.current().muted()));
    }
    public static Component Label(CharSequence text) {
        return new LabelNode(text.toString()).style(Themes.current().label());
    }

    // ===================== LAYOUT =====================
    public static Component Column(Component... children)  { return new ColumnNode(List.of(children)); }
    public static Component Row(Component... children)     { return new RowNode(List.of(children)); }
    public static Component Stack(Component... children)   { return new StackNode(List.of(children)); }
    public static Component Wrap(Component... children)    { return new WrapNode(List.of(children)); }
    public static Component Center(Component child)        { return new CenterNode(child); }
    /** Alinea un hijo en el espacio disponible: -1 inicio, 0 centro, 1 fin (como Flutter Align). */
    public static Component Align(Component child)         { return new AlignNode(child, 0, 0, null, null); }
    public static Component Align(Component child, double alignX, double alignY) {
        return new AlignNode(child, alignX, alignY, null, null);
    }
    public static Component Align(Component child, double alignX, double alignY,
                                  Double widthFactor, Double heightFactor) {
        return new AlignNode(child, alignX, alignY, widthFactor, heightFactor);
    }
    /** Ancla un hijo de un {@link #Stack} a los bordes (dp, null = sin anclar). Solo vale dentro de Stack. */
    public static Component Positioned(Component child, Double left, Double top, Double right, Double bottom) {
        return new PositionedNode(child, left, top, right, bottom);
    }
    public static Component Positioned(Component child, double left, double top) {
        return new PositionedNode(child, left, top, null, null);
    }
    public static Component Expanded(Component child)      { return new ExpandedNode(child, 1); }
    public static Component Expanded(Component child, int flex) { return new ExpandedNode(child, flex); }
    public static Component Gap(double dp)                 { return new GapNode(dp); }
    public static Component Divider()                      { return new DividerNode(); }
    public static Component Spacer()                       { return new SpacerNode(); }

    // ===================== BOTONES =====================
    public static Component Primary(CharSequence label, Runnable action)  { return new PrimaryButtonNode(label.toString(), action); }
    public static Component Danger(CharSequence label, Runnable action)   { return new DangerButtonNode(label.toString(), action); }
    public static Component Success(CharSequence label, Runnable action)  { return new SuccessButtonNode(label.toString(), action); }
    public static Component Ghost(CharSequence label, Runnable action)    { return new GhostButtonNode(label.toString(), action); }
    public static Component IconBtn(int iconRes, Runnable action)         { return new IconButtonNode(iconRes, action, null); }
    public static Component IconBtn(Glyph glyph, Runnable action)         { return new IconButtonNode(0, action, glyph); }
    public static Component Fab(int iconRes, Runnable action)             { return new FabNode(iconRes, action, null); }
    public static Component Fab(Glyph glyph, Runnable action)             { return new FabNode(0, action, glyph); }
    public static Component Chip(CharSequence label)                      { return new ChipNode(label.toString(), null).style(Themes.current().chip()); }
    public static Component Chip(CharSequence label, Runnable onClose)    { return new ChipNode(label.toString(), onClose).style(Themes.current().chip()); }

    // ===================== CONTENEDORES =====================
    public static Component Screen(Component header, Component body) {
        return new ScreenNode(header, body).style(Themes.current().screen());
    }
    public static Component Header(CharSequence title) {
        return new HeaderNode(title.toString()).style(Themes.current().header());
    }
    /** Header con leading (p. ej. boton atras) y acciones a la derecha, estilo AppBar. */
    public static Component Header(CharSequence title, Component leading, Component... actions) {
        return new HeaderNode(title.toString(), leading, List.of(actions)).style(Themes.current().header());
    }
    public static Component Card(Component... children) {
        return new CardNode(List.of(children)).style(Themes.current().card());
    }
    public static Component Item(int iconRes, CharSequence title, CharSequence subtitle) {
        return new ItemNode(iconRes, title.toString(), subtitle.toString(), null, null).style(Themes.current().item());
    }
    public static Component Item(int iconRes, CharSequence title, CharSequence subtitle, Runnable action) {
        return new ItemNode(iconRes, title.toString(), subtitle.toString(), action, null).style(Themes.current().item());
    }
    public static Component Item(Glyph glyph, CharSequence title, CharSequence subtitle) {
        return new ItemNode(0, title.toString(), subtitle.toString(), null, glyph).style(Themes.current().item());
    }
    public static Component Item(Glyph glyph, CharSequence title, CharSequence subtitle, Runnable action) {
        return new ItemNode(0, title.toString(), subtitle.toString(), action, glyph).style(Themes.current().item());
    }
    /**
     * Fila completa estilo Flutter ListTile: leading + titulo/subtitulo +
     * trailing, con tap en toda la fila. Compuesto sin nodo propio.
     */
    public static Component ListTile(Component leading, CharSequence title, CharSequence subtitle,
                                     Component trailing, Runnable onTap) {
        java.util.ArrayList<Component> parts = new java.util.ArrayList<>();
        if (leading != null) {
            parts.add(leading);
            parts.add(Gap(Space.MD));
        }
        java.util.ArrayList<Component> texts = new java.util.ArrayList<>();
        texts.add(Body(title).style(colibriui.core.Style.empty().bold()));
        if (subtitle != null && !subtitle.isEmpty()) texts.add(Caption(subtitle));
        parts.add(Expanded(Column(texts.toArray(new Component[0]))));
        if (trailing != null) {
            parts.add(Gap(Space.MD));
            parts.add(trailing);
        }
        Component row = Row(parts.toArray(new Component[0])).style(Themes.current().item());
        return onTap != null ? row.onClick(onTap) : row;
    }
    public static Component ListTile(CharSequence title, CharSequence subtitle, Runnable onTap) {
        return ListTile(null, title, subtitle, null, onTap);
    }
    public static Component Section(CharSequence title, Component... children) {
        return new SectionNode(title.toString(), List.of(children));
    }
    public static Component Badge(Component child, CharSequence label) {
        return new BadgeNode(child, label.toString());
    }
    public static Component Avatar(int iconRes)            { return new AvatarNode(null, iconRes, 48, null); }
    public static Component Avatar(int iconRes, double sizeDp) { return new AvatarNode(null, iconRes, sizeDp, null); }
    public static Component Avatar(CharSequence url)       { return new AvatarNode(url.toString(), 0, 48, null); }
    public static Component Avatar(CharSequence url, double sizeDp) { return new AvatarNode(url.toString(), 0, sizeDp, null); }
    public static Component Avatar(Glyph glyph)            { return new AvatarNode(null, 0, 48, glyph); }
    public static Component Avatar(Glyph glyph, double sizeDp) { return new AvatarNode(null, 0, sizeDp, glyph); }
    public static Component Drawer(Component... children)  { return new DrawerNode(List.of(children)); }

    // ===================== LISTAS Y GRIDS =====================
    public static Component List(Component... children) {
        return new ListNode(List.of(children)).style(Themes.current().list());
    }
    /** Lista para datos: {@code renderer} convierte cada item en un Component. MVP sin virtualizacion (ver docs). */
    public static <T> Component LazyList(List<T> items, Function<? super T, Component> renderer) {
        @SuppressWarnings("unchecked")
        Function<Object, Component> f = (Function<Object, Component>) (Function<?, ?>) renderer;
        return new LazyListNode(List.copyOf(items), f);
    }
    /** Alias expresivo de {@link #LazyList(List, Function)} cuando el origen es un array/lista de un tipo de dominio. */
    public static <T> Component Items(List<T> items, Function<? super T, Component> renderer) {
        return LazyList(items, renderer);
    }
    public static Component Grid(int columns, Component... children) {
        return new GridNode(columns, List.of(children));
    }
    public static Component Scroll(Component child) { return new ScrollNode(child); }
    /** Como {@link #Scroll} pero con desplazamiento horizontal. */
    public static Component ScrollHorizontal(Component child) { return new ScrollHorizontalNode(child); }
    public static Component PullToRefresh(Component child, Runnable onRefresh) {
        return new PullToRefreshNode(child, onRefresh);
    }
    public static Component EmptyState(int iconRes, CharSequence title, CharSequence subtitle) {
        return new EmptyStateNode(iconRes, title.toString(), subtitle.toString(), null, null);
    }
    public static Component EmptyState(int iconRes, CharSequence title, CharSequence subtitle, Component action) {
        return new EmptyStateNode(iconRes, title.toString(), subtitle.toString(), action, null);
    }
    public static Component EmptyState(Glyph glyph, CharSequence title, CharSequence subtitle) {
        return new EmptyStateNode(0, title.toString(), subtitle.toString(), null, glyph);
    }
    public static Component EmptyState(Glyph glyph, CharSequence title, CharSequence subtitle, Component action) {
        return new EmptyStateNode(0, title.toString(), subtitle.toString(), action, glyph);
    }

    // ===================== INPUT =====================
    public static Component Field(CharSequence placeholder)                       { return new FieldNode(placeholder.toString(), null); }
    public static Component Field(CharSequence placeholder, State<String> state)  { return new FieldNode(placeholder.toString(), state); }
    public static Component Password(CharSequence placeholder)                    { return new PasswordNode(placeholder.toString(), null); }
    public static Component Password(CharSequence placeholder, State<String> state) { return new PasswordNode(placeholder.toString(), state); }
    public static Component FieldNumber(CharSequence placeholder)                 { return new FieldNumberNode(placeholder.toString(), null); }
    public static Component FieldNumber(CharSequence placeholder, State<String> state) { return new FieldNumberNode(placeholder.toString(), state); }
    public static Component TextArea(CharSequence placeholder)                    { return new TextAreaNode(placeholder.toString(), null); }
    public static Component TextArea(CharSequence placeholder, State<String> state) { return new TextAreaNode(placeholder.toString(), state); }
    public static Component Check(CharSequence label, State<Boolean> state)       { return new CheckNode(label.toString(), state); }
    public static Component Toggle(CharSequence label, State<Boolean> state)      { return new ToggleNode(label.toString(), state); }
    /**
     * Campo con etiqueta y error opcional (compuesto). Lee {@code errorState}
     * al componerse: observa ese estado en tu pantalla si debe repintar solo,
     * o actualiza el error junto con otro estado ya observado.
     */
    public static Component LabeledField(CharSequence label, CharSequence placeholder,
                                         State<String> state, State<String> errorState) {
        String error = errorState == null || errorState.get() == null ? "" : errorState.get();
        return Column(
            Label(label),
            Gap(Space.SM),
            Field(placeholder, state),
            error.isEmpty() ? Body("") : Caption(error)
                .style(colibriui.core.Style.empty().fg(colibriui.theme.Colors.RED))
        );
    }
    public static Component LabeledField(CharSequence label, CharSequence placeholder, State<String> state) {
        return LabeledField(label, placeholder, state, null);
    }
    /** Fila táctil completa con checkbox a la derecha (compuesto estilo Flutter *ListTile). */
    public static Component CheckboxListTile(CharSequence label, CharSequence subtitle, State<Boolean> state) {
        return Row(
            Expanded(Column(
                Body(label).style(colibriui.core.Style.empty().bold()),
                subtitle == null || subtitle.isEmpty() ? Body("") : Caption(subtitle)
            )),
            Gap(Space.MD),
            Check("", state).contentDescription(label.toString())
        ).style(Themes.current().item())
         .onClick(() -> state.update(v -> !Boolean.TRUE.equals(v)));
    }
    /** Fila táctil completa con switch a la derecha (compuesto estilo Flutter *ListTile). */
    public static Component SwitchListTile(CharSequence label, CharSequence subtitle, State<Boolean> state) {
        return Row(
            Expanded(Column(
                Body(label).style(colibriui.core.Style.empty().bold()),
                subtitle == null || subtitle.isEmpty() ? Body("") : Caption(subtitle)
            )),
            Gap(Space.MD),
            Toggle("", state).contentDescription(label.toString())
        ).style(Themes.current().item())
         .onClick(() -> state.update(v -> !Boolean.TRUE.equals(v)));
    }
    public static Component Slider(double min, double max, State<Double> state)   { return new SliderNode(min, max, 0, state); }
    public static Component Slider(double min, double max, double step, State<Double> state) {
        return new SliderNode(min, max, step, state);
    }
    @SuppressWarnings("unchecked")
    public static <T> Component Radio(CharSequence label, State<T> state, T value) {
        return new RadioNode(label.toString(), (State<Object>) (State<?>) state, value);
    }
    /** Grupo de radios desde opciones de texto sobre un mismo {@code State<String>} (compuesto). */
    public static Component RadioGroup(List<String> options, State<String> selected) {
        java.util.ArrayList<Component> rows = new java.util.ArrayList<>();
        boolean first = true;
        for (String option : options) {
            if (!first) rows.add(Gap(Space.SM));
            first = false;
            rows.add(Radio(option, selected, option));
        }
        return Column(rows.toArray(new Component[0]));
    }
    public static Component Dropdown(CharSequence placeholder, List<String> options) {
        return new DropdownNode(placeholder.toString(), options, null);
    }
    public static Component Dropdown(CharSequence placeholder, List<String> options, State<String> state) {
        return new DropdownNode(placeholder.toString(), options, state);
    }
    public static Component DatePicker(State<String> state) { return new DatePickerNode(state); }
    public static Component TimePicker(State<String> state) { return new TimePickerNode(state); }
    public static Component SearchBar(CharSequence placeholder, Consumer<String> onQuery) {
        return new SearchBarNode(placeholder.toString(), onQuery);
    }

    // ===================== MEDIA =====================
    public static Component Image(CharSequence url)        { return new ImageNode(url.toString()); }
    /** Imagen con encaje en su marco (COVER recorta, CONTAIN cabe entero, FILL estira). */
    public static Component Image(CharSequence url, ImageFit fit) { return new ImageNode(url.toString(), fit); }
    public static Component Icon(int iconRes)              { return new IconNode(iconRes, 24, null, null); }
    public static Component Icon(int iconRes, double sizeDp) { return new IconNode(iconRes, sizeDp, null, null); }
    public static Component Icon(Glyph glyph)              { return new IconNode(0, 24, glyph, null); }
    public static Component Icon(Glyph glyph, double sizeDp) { return new IconNode(0, sizeDp, glyph, null); }
    public static Component Icon(Glyph glyph, Color color) { return new IconNode(0, 24, glyph, color); }
    public static Component Icon(Glyph glyph, double sizeDp, Color color) { return new IconNode(0, sizeDp, glyph, color); }
    public static Component Svg(CharSequence asset)        { return new SvgNode(asset.toString()); }
    public static Component Video(CharSequence url)        { return new VideoNode(url.toString()); }

    // ===================== FEEDBACK DECLARATIVO =====================
    public static Component Loading()                      { return new LoadingNode(null); }
    public static Component Loading(CharSequence message)  { return new LoadingNode(message.toString()); }
    public static Component ProgressBar(double progress)   { return new ProgressBarNode(progress); }

    // ===================== NAVEGACION DECLARATIVA =====================
    /** Crea la definicion de un tab para {@link #Tabs(Tab[])}. */
    public static Tab Tab(int iconRes, CharSequence label, Supplier<Screen> screen) {
        return new Tab(iconRes, label.toString(), screen, null);
    }
    public static Tab Tab(Glyph glyph, CharSequence label, Supplier<Screen> screen) {
        return new Tab(0, label.toString(), screen, glyph);
    }
    public static Component Tabs(State<Integer> selected, Tab... tabs) {
        return new TabsNode(List.of(tabs), selected, true);
    }

    // ================================================================
    // PREMIUM (catalogo "lindo"): tokens Radius/Space/Gradients/Shadows
    // ================================================================

    // ---------- Badges y pills ----------
    public static Component Pill(CharSequence label)               { return new PillNode(label.toString(), null); }
    public static Component Pill(CharSequence label, Color color)  { return new PillNode(label.toString(), color); }
    /** Pill con × para eliminar (alias expresivo de Chip con cierre). */
    public static Component Tag(CharSequence label, Runnable onClose) { return Chip(label, onClose); }
    public static Component StatusDot(Color color)                 { return new StatusDotNode(color); }
    public static Component StatusDot(Color color, CharSequence label) {
        return Row(new StatusDotNode(color), Gap(Space.XS), Body(label));
    }
    public static Component Trend(CharSequence text) {
        String t = text.toString();
        return new TrendNode(t, !t.startsWith("-"));
    }
    public static Component Trend(CharSequence text, boolean positive) {
        return new TrendNode(text.toString(), positive);
    }

    // ---------- Cards premium ----------
    public static Component ElevatedCard(Component... children) {
        return new CardNode(List.of(children))
            .style(Themes.current().card()
                .merge(StyleBuilders.shadow(Shadows.MEDIUM))
                .border(1, Color.hex("#F0F0F0")));
    }
    public static Component GradientCard(Component... children) {
        return new GradientCardNode(List.of(children), Gradients.OCEAN);
    }
    public static Component GradientCard(Gradient gradient, Component... children) {
        return new GradientCardNode(List.of(children), gradient);
    }
    public static Component ImageCard(CharSequence url, CharSequence title, CharSequence subtitle, Runnable action) {
        Component card = Card(
            Column(
                ImageRounded(url, Radius.LG, 180),
                Gap(Space.MD),
                Subheading(title),
                Caption(subtitle)
            )
        );
        return action != null ? card.onClick(action) : card;
    }
    public static Component ProfileCard(CharSequence avatarUrl, CharSequence name, CharSequence role, Runnable action) {
        Component card = Card(Row(
            Avatar(avatarUrl, 64),
            Gap(Space.LG),
            Expanded(Column(
                Body(name).style(colibriui.core.Style.empty().bold()),
                Caption(role)
            )),
            Body("›").style(StyleBuilders.font(28, true).fg(Colors.GRAY))
        ));
        return action != null ? card.onClick(action) : card;
    }
    public static Component StatCard(CharSequence value, CharSequence label, CharSequence trend, int iconRes) {
        return statCardWithIcon(value, label, trend, IconInCircle(iconRes, Colors.INDIGO, 40));
    }
    public static Component StatCard(CharSequence value, CharSequence label, CharSequence trend, Glyph glyph) {
        return statCardWithIcon(value, label, trend, IconInCircle(glyph, Colors.INDIGO, 40));
    }
    private static Component statCardWithIcon(CharSequence value, CharSequence label, CharSequence trend, Component icon) {
        return Card(Column(
            Row(Spacer(), icon),
            Gap(Space.SM),
            Body(value).style(StyleBuilders.font(36, true)),
            Caption(label),
            trend != null ? Trend(trend) : Body("")
        ));
    }
    public static Component PricingCard(CharSequence plan, CharSequence price, List<String> features,
                                        Runnable action, boolean highlighted) {
        java.util.ArrayList<Component> parts = new java.util.ArrayList<>();
        if (highlighted) { parts.add(Pill("POPULAR", Colors.INDIGO)); parts.add(Gap(Space.SM)); }
        parts.add(Subheading(plan));
        parts.add(Body(price).style(StyleBuilders.font(24, true).fg(highlighted ? Colors.INDIGO : Colors.BLACK)));
        parts.add(Gap(Space.SM));
        for (String f : features) parts.add(Body("✓ " + f));
        parts.add(Gap(Space.MD));
        parts.add(highlighted ? Primary("Elegir plan", action) : Ghost("Elegir plan", action));
        Component card = new CardNode(parts).style(Themes.current().card());
        if (highlighted) {
            card = card.style(colibriui.core.Style.empty().border(2, Colors.INDIGO));
        }
        return card;
    }
    public static Component NotificationCard(Glyph glyph, CharSequence title, CharSequence body,
                                             CharSequence time, boolean unread) {
        java.util.ArrayList<Component> row = new java.util.ArrayList<>();
        if (unread) { row.add(new StatusDotNode(Colors.INDIGO)); row.add(Gap(Space.SM)); }
        row.add(IconInCircle(glyph, Colors.INDIGO, 40));
        row.add(Gap(Space.MD));
        row.add(Column(
            Body(title).style(colibriui.core.Style.empty().bold()),
            Body(body),
            Caption(time)
        ));
        row.add(Spacer());
        return Card(new RowNode(row));
    }
    public static Component NotificationCard(int iconRes, CharSequence title, CharSequence body,
                                             CharSequence time, boolean unread) {
        java.util.ArrayList<Component> row = new java.util.ArrayList<>();
        if (unread) { row.add(new StatusDotNode(Colors.INDIGO)); row.add(Gap(Space.SM)); }
        row.add(IconInCircle(iconRes, Colors.INDIGO, 40));
        row.add(Gap(Space.MD));
        row.add(Column(
            Body(title).style(colibriui.core.Style.empty().bold()),
            Body(body),
            Caption(time)
        ));
        row.add(Spacer());
        return Card(new RowNode(row));
    }

    // ---------- Datos y metricas ----------
    public static Component ProgressRing(double progress)                 { return new ProgressRingNode(progress, 120); }
    public static Component ProgressRing(double progress, double sizeDp)  { return new ProgressRingNode(progress, sizeDp); }
    public static Component Rating(int value)                             { return new RatingNode(value, 5); }
    public static Component Rating(int value, int max)                    { return new RatingNode(value, max); }
    public static Component RatingInput(State<Integer> state)             { return new RatingInputNode(state, 5); }
    public static Component RatingInput(State<Integer> state, int max)    { return new RatingInputNode(state, max); }
    public static Component Sparkline(List<Double> values)                { return new SparklineNode(values, null, 48); }
    public static Component Sparkline(List<Double> values, Color color)   { return new SparklineNode(values, color, 48); }
    public static Component Sparkline(List<Double> values, Color color, double heightDp) {
        return new SparklineNode(values, color, heightDp);
    }
    public static Component Stat(CharSequence label, CharSequence value) {
        return Column(Caption(label), Body(value).style(StyleBuilders.font(20, true)));
    }
    public static Component Stat(CharSequence label, CharSequence value, CharSequence trend) {
        return Column(
            Caption(label),
            Body(value).style(StyleBuilders.font(20, true)),
            trend != null ? Trend(trend) : Body("")
        );
    }
    public static Component Timeline(Step... steps) {
        java.util.ArrayList<Component> rows = new java.util.ArrayList<>();
        for (int i = 0; i < steps.length; i++) {
            Step step = steps[i];
            Color circleColor = switch (step.state()) {
                case DONE -> Colors.GREEN;
                case ACTIVE -> Colors.INDIGO;
                case PENDING -> Colors.GRAY;
            };
            String glyph = step.state() == StepState.DONE ? "✓" : String.valueOf(i + 1);
            Component circle = Body(glyph).style(
                colibriui.core.Style.empty().font(13).bold().fg(Colors.WHITE)
                    .bg(circleColor).round(Radius.FULL).pad(8).center());
            rows.add(Row(
                circle,
                Gap(Space.MD),
                Column(
                    Body(step.title()).style(step.state() == StepState.ACTIVE ? colibriui.core.Style.empty().bold() : colibriui.core.Style.empty()),
                    Caption(step.time())
                )
            ));
            if (i < steps.length - 1) {
                rows.add(Row(
                    Gap(Space.MD),
                    Divider().style(colibriui.core.Style.empty().width(2).height(20).bg(Colors.GRAY_LIGHT)),
                    Body("")
                ));
            }
        }
        return new ColumnNode(rows);
    }
    public static Component Stepper(int current, int total, String... labels) {
        java.util.ArrayList<Component> rowParts = new java.util.ArrayList<>();
        for (int i = 1; i <= total; i++) {
            boolean done = i < current;
            boolean active = i == current;
            Color c = done ? Colors.GREEN : active ? Colors.INDIGO : Colors.GRAY;
            String glyph = done ? "✓" : String.valueOf(i);
            rowParts.add(Body(glyph).style(
                colibriui.core.Style.empty().font(13).bold().fg(Colors.WHITE)
                    .bg(c).round(Radius.FULL).pad(8).center()));
            if (i < total) {
                rowParts.add(Body("─").style(colibriui.core.Style.empty().fg(done ? Colors.GREEN : Colors.GRAY_LIGHT)));
            }
        }
        Component circles = new RowNode(rowParts);
        if (labels.length == 0) return circles;
        java.util.ArrayList<Component> labelParts = new java.util.ArrayList<>();
        for (String label : labels) {
            labelParts.add(Expanded(Caption(label).style(colibriui.core.Style.empty().center())));
        }
        return Column(circles, Gap(Space.XS), new RowNode(labelParts));
    }

    // ---------- Estructura avanzada ----------
    public static Component Accordion(CharSequence title, Component content) {
        return new AccordionNode(title.toString(), content, State.of(false));
    }
    public static Component Accordion(CharSequence title, Component content, State<Boolean> expanded) {
        return new AccordionNode(title.toString(), content, expanded);
    }
    public static Component Segmented(List<String> options, State<Integer> selected) {
        return new SegmentedNode(options, selected);
    }
    @SuppressWarnings("unchecked")
    public static Component ChipGroup(List<String> options, State<String> selected) {
        Component[] chips = new Component[options.size()];
        for (int i = 0; i < options.size(); i++) {
            String option = options.get(i);
            boolean isSelected = option.equals(selected.get());
            // Seleccionado = Pill indigo suave (fondo al 15% + texto indigo, radio FULL garantizado).
            chips[i] = (isSelected ? Pill(option, Colors.INDIGO) : Chip(option))
                .onClick(() -> selected.set(option));
        }
        return Wrap(chips);
    }
    public static Component Hero(Component header, Component body) { return new HeroNode(header, body, 240); }
    public static Component Hero(Component header, Component body, double heightDp) {
        return new HeroNode(header, body, heightDp);
    }
    public static Component ErrorState(int iconRes, CharSequence title, CharSequence subtitle, Runnable retryAction) {
        return new ErrorStateNode(iconRes, title.toString(), subtitle.toString(), retryAction, null);
    }
    public static Component ErrorState(Glyph glyph, CharSequence title, CharSequence subtitle, Runnable retryAction) {
        return new ErrorStateNode(0, title.toString(), subtitle.toString(), retryAction, glyph);
    }
    /** Como Tabs pero anclada abajo, con pill en el tab activo (bottom navigation). */
    public static Component BottomNav(State<Integer> selected, Tab... tabs) {
        return new TabsNode(List.of(tabs), selected, true);
    }
    /** Tabs horizontales ancladas arriba (bajo el Header). */
    public static Component TopTabs(State<Integer> selected, Tab... tabs) {
        return new TabsNode(List.of(tabs), selected, false);
    }

    // ---------- Media premium ----------
    public static Component IconInCircle(int iconRes)                          { return new IconInCircleNode(iconRes, null, 40, null); }
    public static Component IconInCircle(int iconRes, Color color)             { return new IconInCircleNode(iconRes, color, 40, null); }
    public static Component IconInCircle(int iconRes, Color color, double sizeDp) {
        return new IconInCircleNode(iconRes, color, sizeDp, null);
    }
    public static Component IconInCircle(Glyph glyph)                          { return new IconInCircleNode(0, null, 40, glyph); }
    public static Component IconInCircle(Glyph glyph, Color color)             { return new IconInCircleNode(0, color, 40, glyph); }
    public static Component IconInCircle(Glyph glyph, Color color, double sizeDp) {
        return new IconInCircleNode(0, color, sizeDp, glyph);
    }
    public static Component ImageRounded(CharSequence url)                          { return new ImageRoundedNode(url.toString(), Radius.LG, 180); }
    public static Component ImageRounded(CharSequence url, double radiusDp)         { return new ImageRoundedNode(url.toString(), radiusDp, 180); }
    public static Component ImageRounded(CharSequence url, double radiusDp, double heightDp) {
        return new ImageRoundedNode(url.toString(), radiusDp, heightDp);
    }
    public static Component VideoThumbnail(CharSequence url, CharSequence thumbnailUrl, Runnable onPlay) {
        return new VideoThumbnailNode(url.toString(), thumbnailUrl.toString(), onPlay);
    }
    public static Component AvatarWithLabel(CharSequence url, CharSequence name, CharSequence subtitle) {
        return Row(
            Avatar(url, 40),
            Gap(Space.MD),
            Column(
                Body(name).style(colibriui.core.Style.empty().bold()),
                Caption(subtitle)
            )
        );
    }

    // ---------- Input premium ----------
    public static Component FieldIcon(int iconRes, CharSequence placeholder) {
        return new FieldIconNode(iconRes, placeholder.toString(), null);
    }
    public static Component FieldIcon(int iconRes, CharSequence placeholder, State<String> state) {
        return new FieldIconNode(iconRes, placeholder.toString(), state);
    }
    /** Contraseña con indicador de fortaleza (barra de color + etiqueta). */
    public static Component FieldPassword(CharSequence placeholder, State<String> state) {
        String value = state == null || state.get() == null ? "" : state.get();
        int strength = passwordStrength(value); // 0 debil, 1 media, 2 fuerte
        Color barColor = switch (strength) {
            case 2 -> Colors.GREEN;
            case 1 -> Colors.AMBER;
            default -> Colors.RED;
        };
        String label = switch (strength) {
            case 2 -> "Contraseña fuerte";
            case 1 -> "Contraseña media";
            default -> "Contraseña débil";
        };
        return Column(
            Password(placeholder, state),
            Gap(Space.SM),
            Divider().style(colibriui.core.Style.empty().height(6).round(4).bg(barColor)),
            Gap(Space.XS),
            Caption(label)
        );
    }
    private static int passwordStrength(String value) {
        if (value.length() < 6) return 0;
        boolean digit = value.chars().anyMatch(Character::isDigit);
        boolean letter = value.chars().anyMatch(Character::isLetter);
        boolean upper = value.chars().anyMatch(Character::isUpperCase);
        boolean symbol = value.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
        if (value.length() >= 10 && digit && letter && (upper || symbol)) return 2;
        if (value.length() >= 8 && digit && letter) return 1;
        return 0;
    }
    public static Component FieldOTP(int length, State<String> state) {
        return new FieldOTPNode(length, state);
    }

    // ---------- Feedback premium ----------
    public static Component Skeleton(double widthDp, double heightDp) {
        return new SkeletonNode(widthDp, heightDp, Radius.SM);
    }
    public static Component Skeleton(double widthDp, double heightDp, double radiusDp) {
        return new SkeletonNode(widthDp, heightDp, radiusDp);
    }
    public static Component SkeletonCard() {
        return Card(Column(
            Row(
                Skeleton(48, 48, Radius.FULL),
                Gap(Space.MD),
                Column(Skeleton(160, 14, Space.XS), Gap(Space.SM), Skeleton(110, 14, Space.XS))
            ),
            Gap(Space.MD),
            Skeleton(0, 36, Radius.SM)
        ));
    }
    public static Component LoadingOverlay(Component child, State<Boolean> loading) {
        return new LoadingOverlayNode(child, loading);
    }

    // ---------- Navegacion premium ----------
    public static Component FabExtended(int iconRes, CharSequence label, Runnable action) {
        return new FabExtendedNode(iconRes, label.toString(), action, null);
    }
    public static Component FabExtended(Glyph glyph, CharSequence label, Runnable action) {
        return new FabExtendedNode(0, label.toString(), action, glyph);
    }
    public static Component DrawerHeader(CharSequence url, CharSequence name, CharSequence email) {
        return new DrawerHeaderNode(url.toString(), name.toString(), email.toString());
    }
    public static Component Breadcrumb(String... path) {
        return new BreadcrumbNode(List.of(path));
    }

    // ---------- Animaciones declarativas ----------
    public static Component AnimatedVisibility(boolean visible, Component child) {
        return new AnimatedVisibilityNode(visible, child);
    }
    public static Component AnimatedCrossfade(Component first, Component second, boolean showFirst) {
        return new AnimatedCrossfadeNode(first, second, showFirst);
    }

    // ---------- Pulse / stress-test ----------
    /** Preview de camara en vivo controlada por State (frontal, flash, captura, ruta foto). */
    public static Component CameraPreview(State<Boolean> front, State<Boolean> flash,
                                          State<Integer> captureSignal, State<String> photoPath) {
        return new CameraPreviewNode(front, flash, captureSignal, photoPath, false);
    }
    public static Component CameraPreview(State<Boolean> front, State<Boolean> flash,
                                          State<Integer> captureSignal, State<String> photoPath,
                                          boolean faceDetect) {
        return new CameraPreviewNode(front, flash, captureSignal, photoPath, faceDetect);
    }
    /** Brújula con aguja según el rumbo (ver Sensors.heading en el módulo android). */
    public static Component Compass(State<Double> heading) { return new CompassNode(heading, 120); }
    public static Component Compass(State<Double> heading, double sizeDp) {
        return new CompassNode(heading, sizeDp);
    }
    public static Component Waveform()                                   { return new WaveformNode(48, null); }
    public static Component Waveform(double heightDp)                    { return new WaveformNode(heightDp, null); }
    public static Component Waveform(double heightDp, Color color)       { return new WaveformNode(heightDp, color); }
    public static Component Particles()                                  { return new ParticlesNode(null, 24); }
    public static Component Particles(Color color, int count)            { return new ParticlesNode(color, count); }
    public static Component BarChart(List<Double> values)                { return new BarChartNode(values, null, 140); }
    public static Component BarChart(List<Double> values, Color color)   { return new BarChartNode(values, color, 140); }
    public static Component BarChart(List<Double> values, Color color, double heightDp) {
        return new BarChartNode(values, color, heightDp);
    }
    public static Component PieChart(List<Double> values, List<Color> colors) {
        return new PieChartNode(values, colors, 160);
    }
    public static Component PieChart(List<Double> values, List<Color> colors, double sizeDp) {
        return new PieChartNode(values, colors, sizeDp);
    }
    public static Component RollingCounter(double target)                { return new RollingCounterNode(target, 0); }
    public static Component RollingCounter(double target, int decimals)  { return new RollingCounterNode(target, decimals); }
    public static Component Map(List<MapPin> pins, State<Integer> selected) {
        return new MapNode(pins, selected);
    }
    public static Component BottomSheet(State<Boolean> open, Component... children) {
        return new BottomSheetNode(List.of(children), open);
    }
    /**
     * Dialogo declarativo centrado y controlado por {@code open}: tus botones
     * de accion cierran escribiendo {@code open.set(false)}. Tocar fuera
     * tambien cierra. Ponlo en un {@code Stack} sobre el contenido a tapar.
     */
    public static Component Dialog(State<Boolean> open, CharSequence title, Component content,
                                   Component... actions) {
        return new DialogNode(open, title == null ? "" : title.toString(), content,
            List.of(actions), true);
    }
    public static Component Dialog(State<Boolean> open, CharSequence title, Component content,
                                   boolean dismissible, Component... actions) {
        return new DialogNode(open, title == null ? "" : title.toString(), content,
            List.of(actions), dismissible);
    }
}
