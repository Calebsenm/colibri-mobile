package colibriui.core.nodes.text;

import java.util.Objects;

import colibriui.core.Component;

/** Subtitulo de seccion (h2). */
public record SubheadingNode(String text) implements Component {
    public SubheadingNode { Objects.requireNonNull(text, "text"); }
}
