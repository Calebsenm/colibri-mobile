package colibriui.core.nodes.media;

/** Como encaja una imagen en su marco (inspirado en BoxFit de Flutter). */
public enum ImageFit {
    /** Escala hasta llenar recortando (CENTER_CROP). */
    COVER,
    /** Escala para caber entero sin recortar (CENTER_INSIDE). */
    CONTAIN,
    /** Estira deformando hasta llenar (FIT_XY). */
    FILL
}
