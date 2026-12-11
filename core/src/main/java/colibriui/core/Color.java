package colibriui.core;

import java.util.Objects;

/**
 * Color RGBA propio del framework.
 *
 * <p>No se usa {@code java.awt.Color} porque AWT no existe en Android.
 * El renderer convierte a ARGB entero con {@link #toArgb()}.
 */
public record Color(int r, int g, int b, int a) {

    public Color {
        requireRange(r, "r"); requireRange(g, "g"); requireRange(b, "b"); requireRange(a, "a");
    }

    private static void requireRange(int v, String name) {
        if (v < 0 || v > 255) throw new IllegalArgumentException("Canal '" + name + "' fuera de rango 0..255: " + v);
    }

    public static Color rgb(int r, int g, int b) { return new Color(r, g, b, 255); }
    public static Color rgba(int r, int g, int b, int a) { return new Color(r, g, b, a); }

    /** Acepta {@code #RRGGBB} o {@code #AARRGGBB}. */
    public static Color hex(String hex) {
        Objects.requireNonNull(hex, "hex");
        String s = hex.startsWith("#") ? hex.substring(1) : hex;
        if (s.length() == 6) {
            int v = Integer.parseInt(s, 16);
            return new Color((v >> 16) & 0xFF, (v >> 8) & 0xFF, v & 0xFF, 255);
        }
        if (s.length() == 8) {
            long v = Long.parseLong(s, 16); // no cabe en int con signo si alpha >= 0x80
            return new Color((int) (v >> 16) & 0xFF, (int) (v >> 8) & 0xFF, (int) v & 0xFF, (int) (v >> 24) & 0xFF);
        }
        throw new IllegalArgumentException("Formato de color no valido (usa #RRGGBB o #AARRGGBB): " + hex);
    }

    /** Entero ARGB listo para las APIs de Android. */
    public int toArgb() { return (a << 24) | (r << 16) | (g << 8) | b; }

    public String toHexString() {
        return a == 255
            ? String.format("#%02X%02X%02X", r, g, b)
            : String.format("#%02X%02X%02X%02X", a, r, g, b);
    }
}
