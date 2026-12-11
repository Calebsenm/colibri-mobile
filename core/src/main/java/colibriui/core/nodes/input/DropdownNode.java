package colibriui.core.nodes.input;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Selector desplegable de opciones (Spinner). {@code state} nullable = sin binding. */
public record DropdownNode(String placeholder, List<String> options, State<String> state) implements Component {
    public DropdownNode {
        Objects.requireNonNull(placeholder, "placeholder");
        options = List.copyOf(options);
    }
}
