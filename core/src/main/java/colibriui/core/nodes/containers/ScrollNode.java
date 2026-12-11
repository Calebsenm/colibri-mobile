package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Envuelve cualquier componente para hacerlo scrolleable (ScrollView). */
public record ScrollNode(Component child) implements Component {
    public ScrollNode { Objects.requireNonNull(child, "child"); }
}
