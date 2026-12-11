package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Selector de fecha nativo. El estado guarda la fecha como String ISO (yyyy-MM-dd). */
public record DatePickerNode(State<String> state) implements Component {
    public DatePickerNode { Objects.requireNonNull(state, "state"); }
}
