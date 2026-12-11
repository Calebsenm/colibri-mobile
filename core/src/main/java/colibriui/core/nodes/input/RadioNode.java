package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/**
 * Radio button dentro de un grupo. El valor del grupo se guarda como Object
 * para admitir State&lt;T&gt; de cualquier tipo via {@code UI.Radio(label, state, value)}.
 * Esta marcado si {@code state.get()} equals a {@code value}.
 */
public record RadioNode(String label, State<Object> state, Object value) implements Component {
    public RadioNode {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(value, "value");
    }
}
