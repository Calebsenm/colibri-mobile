package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;

/** Imagen con esquinas redondeadas y alto fijo (el ratio se resuelve eligiendo heightDp; sin deformar: se recorta con el outline). */
public record ImageRoundedNode(String url, double radiusDp, double heightDp) implements Component {
    public ImageRoundedNode { Objects.requireNonNull(url, "url"); }
}
