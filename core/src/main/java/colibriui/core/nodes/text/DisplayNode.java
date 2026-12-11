package colibriui.core.nodes.text;

import java.util.Objects;

import colibriui.core.Color;
import colibriui.core.Component;

/** Numero/cifra gigante (contador, KPI). {@code color} nullable = color del tema. */
public record DisplayNode(String text, Color color) implements Component {
    public DisplayNode { Objects.requireNonNull(text, "text"); }
}
