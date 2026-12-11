package colibriui.core;

/**
 * Estilo inmutable. Cada metodo fluido devuelve una nueva instancia (record).
 * Todos los campos son nullable: solo se aplica lo definido (ver StyleApplier).
 *
 * <p>Los componentes {@code isBold}/{@code isItalic} se llaman asi para que
 * los builders fluidos {@code bold()}/{@code italic()} no choquen con los
 * accessors generados por el record (Java lo prohibe).
 */
public record Style(
    Double fontSize, Boolean isBold, Boolean isItalic,
    Color color, Alignment align,
    Padding padding, Padding margin,
    Color background, Double radius,
    Double width, Double height, Double opacity,
    Double elevation, Double borderWidth, Color borderColor
) {
    // ---------- builders fluidos ----------
    public Style font(double size)                 { return withFontSize(size); }
    public Style bold()                            { return withBold(true); }
    public Style bold(boolean b)                   { return withBold(b); }
    public Style italic()                          { return withItalic(true); }
    public Style italic(boolean i)                 { return withItalic(i); }
    public Style fg(Color c)                       { return withColor(c); }
    public Style bg(Color c)                       { return withBackground(c); }
    public Style align(Alignment a)                { return withAlign(a); }
    public Style center()                          { return withAlign(Alignment.CENTER); }
    public Style start()                           { return withAlign(Alignment.START); }
    public Style end()                             { return withAlign(Alignment.END); }
    public Style pad(double all)                   { return withPadding(Padding.all(all)); }
    public Style pad(double h, double v)           { return withPadding(Padding.symmetric(h, v)); }
    public Style margin(double all)                { return withMargin(Padding.all(all)); }
    public Style margin(double h, double v)        { return withMargin(Padding.symmetric(h, v)); }
    public Style round(double r)                   { return withRadius(r); }
    public Style size(double w, double h)          { return withSize(w, h); }
    public Style width(double w)                   { return withWidth(w); }
    public Style height(double h)                  { return withHeight(h); }
    public Style opacity(double o)                 { return withOpacity(o); }
    public Style elevation(double e)               { return withElevation(e); }
    public Style border(double w, Color c)         { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, radius, width, height, opacity, elevation, w, c); }

    /**
     * Fusiona {@code other} encima de esta instancia: gana cualquier campo
     * no-nulo de {@code other}. Util para componer tokens del tema con
     * ajustes locales, p. ej. {@code temas.current().h1().fg(RED)} ya es
     * fluido, pero merge permite combinar dos Styles completos.
     */
    public Style merge(Style other) {
        if (other == null) return this;
        return new Style(
            other.fontSize != null ? other.fontSize : fontSize,
            other.isBold != null ? other.isBold : isBold,
            other.isItalic != null ? other.isItalic : isItalic,
            other.color != null ? other.color : color,
            other.align != null ? other.align : align,
            other.padding != null ? other.padding : padding,
            other.margin != null ? other.margin : margin,
            other.background != null ? other.background : background,
            other.radius != null ? other.radius : radius,
            other.width != null ? other.width : width,
            other.height != null ? other.height : height,
            other.opacity != null ? other.opacity : opacity,
            other.elevation != null ? other.elevation : elevation,
            other.borderWidth != null ? other.borderWidth : borderWidth,
            other.borderColor != null ? other.borderColor : borderColor
        );
    }

    // ---------- with* privados ----------
    private Style withFontSize(Double v)    { return new Style(v, isBold, isItalic, color, align, padding, margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withBold(Boolean v)       { return new Style(fontSize, v, isItalic, color, align, padding, margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withItalic(Boolean v)     { return new Style(fontSize, isBold, v, color, align, padding, margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withColor(Color v)        { return new Style(fontSize, isBold, isItalic, v, align, padding, margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withAlign(Alignment v)    { return new Style(fontSize, isBold, isItalic, color, v, padding, margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withPadding(Padding v)    { return new Style(fontSize, isBold, isItalic, color, align, v, margin, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withMargin(Padding v)     { return new Style(fontSize, isBold, isItalic, color, align, padding, v, background, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withBackground(Color v)   { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, v, radius, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withRadius(Double v)      { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, v, width, height, opacity, elevation, borderWidth, borderColor); }
    private Style withSize(Double w, Double h) { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, radius, w, h, opacity, elevation, borderWidth, borderColor); }
    private Style withWidth(Double v)       { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, radius, v, height, opacity, elevation, borderWidth, borderColor); }
    private Style withHeight(Double v)      { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, radius, width, v, opacity, elevation, borderWidth, borderColor); }
    private Style withOpacity(Double v)     { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, radius, width, height, v, elevation, borderWidth, borderColor); }
    private Style withElevation(Double v)   { return new Style(fontSize, isBold, isItalic, color, align, padding, margin, background, radius, width, height, opacity, v, borderWidth, borderColor); }

    public static Style empty() {
        return new Style(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
