package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Campo de texto enmascarado (contrasena). {@code state} nullable. */
public record PasswordNode(String placeholder, State<String> state) implements Component {
    public PasswordNode { Objects.requireNonNull(placeholder, "placeholder"); }
}
