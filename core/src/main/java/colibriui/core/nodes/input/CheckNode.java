package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Checkbox con etiqueta, enlazado bidireccionalmente a un State. */
public record CheckNode(String label, State<Boolean> state) implements Component {
    public CheckNode {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(state, "state");
    }
}
