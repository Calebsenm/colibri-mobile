package colibriui.theme;

/**
 * Sombra suave (offsetY, blur, opacidad). En Android se aproxima con
 * elevacion = blur/2 (la plataforma no expone blur directo): el resultado
 * es una sombra suave y moderna, no la dura de Material clasico.
 */
public record Shadow(double offsetYDp, double blurDp, double alpha) {
    public Shadow {
        if (alpha < 0 || alpha > 1) throw new IllegalArgumentException("alpha fuera de [0,1]: " + alpha);
    }

    /** Elevacion equivalente en dp para este framework. */
    public double toElevationDp() { return blurDp / 2.0; }
}
