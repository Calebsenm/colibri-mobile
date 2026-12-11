package colibriui.core.nodes.text;

import java.util.Objects;

import colibriui.core.Component;

/** Texto normal de lectura. */
public record BodyNode(String text) implements Component {
    public BodyNode { Objects.requireNonNull(text, "text"); }
}
