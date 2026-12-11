package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Campo solo numerico. El valor se enlaza como String. {@code state} nullable. */
public record FieldNumberNode(String placeholder, State<String> state) implements Component {
    public FieldNumberNode { Objects.requireNonNull(placeholder, "placeholder"); }
}
