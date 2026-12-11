package colibriui.core.nodes.text;

import java.util.Objects;

import colibriui.core.Color;
import colibriui.core.Component;

/** Titulo principal de seccion (h1). {@code color} nullable = color del tema. */
public record HeadingNode(String text, Color color) implements Component {
    public HeadingNode { Objects.requireNonNull(text, "text"); }
}
