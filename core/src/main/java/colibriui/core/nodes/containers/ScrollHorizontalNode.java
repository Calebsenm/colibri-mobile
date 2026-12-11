package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Como ScrollNode pero con desplazamiento horizontal (HorizontalScrollView). */
public record ScrollHorizontalNode(Component child) implements Component {
    public ScrollHorizontalNode { Objects.requireNonNull(child, "child"); }
}
