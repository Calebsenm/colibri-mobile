package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Switch (interruptor) con etiqueta, enlazado a un State. */
public record ToggleNode(String label, State<Boolean> state) implements Component {
    public ToggleNode {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(state, "state");
    }
}
