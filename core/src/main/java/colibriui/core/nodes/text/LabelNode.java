package colibriui.core.nodes.text;

import java.util.Objects;

import colibriui.core.Component;

/** Etiqueta de campo de formulario. */
public record LabelNode(String text) implements Component {
    public LabelNode { Objects.requireNonNull(text, "text"); }
}
