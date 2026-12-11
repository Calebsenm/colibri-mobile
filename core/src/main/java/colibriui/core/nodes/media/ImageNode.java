package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;

/** Imagen desde URL (o ruta de asset si no empieza por http). Carga asincrona: pendiente de image-loader (docs). */
public record ImageNode(String url) implements Component {
    public ImageNode { Objects.requireNonNull(url, "url"); }
}
