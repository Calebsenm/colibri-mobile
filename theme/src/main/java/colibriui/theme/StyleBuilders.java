package colibriui.theme;

import colibriui.core.Alignment;
import colibriui.core.Color;
import colibriui.core.Style;

/** Atajos para construir {@link Style} desde cero (lo que se usa en los temas). */
public final class StyleBuilders {
    private StyleBuilders() {}

    // Tipografia
    public static Style font(double size)                        { return Style.empty().font(size); }
    public static Style font(double size, boolean bold)          { return Style.empty().font(size).bold(bold); }
    public static Style font(double size, boolean bold, Alignment a) {
        return Style.empty().font(size).bold(bold).align(a);
    }

    // Color de texto / fondo
    public static Style fg(Color c)  { return Style.empty().fg(c); }
    public static Style bg(Color c)  { return Style.empty().bg(c); }

    /** Sombra suave como elevacion (aproximada: blur/2, ver {@link Shadow}). */
    public static Style shadow(Shadow s)             { return Style.empty().elevation(s.toElevationDp()); }

    // Contenedores
    public static Style pad(double all)              { return Style.empty().pad(all); }
    public static Style pad(double h, double v)      { return Style.empty().pad(h, v); }
    public static Style round(double r)              { return Style.empty().round(r); }
}
