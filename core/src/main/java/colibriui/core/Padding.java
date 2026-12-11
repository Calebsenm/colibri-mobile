package colibriui.core;

/** Espaciado (padding o margen) por lados, en dp. Inmutable. */
public record Padding(double left, double top, double right, double bottom) {

    public static Padding all(double v)            { return new Padding(v, v, v, v); }
    /** h = horizontal (left/right), v = vertical (top/bottom). */
    public static Padding symmetric(double h, double v) { return new Padding(h, v, h, v); }
    public static Padding of(double left, double top, double right, double bottom) {
        return new Padding(left, top, right, bottom);
    }

    public static final Padding ZERO = new Padding(0, 0, 0, 0);
}
