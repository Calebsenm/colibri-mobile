package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Campo multilinea para textos largos. {@code state} nullable. */
public record TextAreaNode(String placeholder, State<String> state) implements Component {
    public TextAreaNode { Objects.requireNonNull(placeholder, "placeholder"); }
}
