package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;

/**
 * Imagen desde URL (o ruta de asset si no empieza por http), con carga
 * asincrona y cache (ImageLoader). {@code fit} decide el encaje en el marco.
 */
public record ImageNode(String url, ImageFit fit) implements Component {
    public ImageNode {
        Objects.requireNonNull(url, "url");
        if (fit == null) fit = ImageFit.COVER;
    }

    /** Compatibilidad: imagen a sangre completa (COVER) por defecto. */
    public ImageNode(String url) { this(url, ImageFit.COVER); }
}
