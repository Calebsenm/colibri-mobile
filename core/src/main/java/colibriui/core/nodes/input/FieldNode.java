package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Campo de texto. {@code state} nullable = sin binding (solo placeholder). */
public record FieldNode(String placeholder, State<String> state) implements Component {
    public FieldNode { Objects.requireNonNull(placeholder, "placeholder"); }
}
