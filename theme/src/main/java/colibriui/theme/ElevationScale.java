package colibriui.theme;

/**
 * Escala de elevacion (dp). Nunca elevaciones arbitrarias: solo
 * 0, 1, 2, 4, 8, 16. Para sombras suaves prefiere {@link Shadows}
 * (blur alto, opacidad baja) sobre la elevacion dura de Android.
 */
public interface ElevationScale {
    double NONE = 0;
    double XS = 1;
    double SM = 2;
    double MD = 4;
    double LG = 8;
    double XL = 16;
}
