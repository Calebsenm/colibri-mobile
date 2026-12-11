package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Selector de hora nativo. El estado guarda la hora como String "HH:mm". */
public record TimePickerNode(State<String> state) implements Component {
    public TimePickerNode { Objects.requireNonNull(state, "state"); }
}
