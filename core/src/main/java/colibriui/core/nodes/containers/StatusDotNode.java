package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Color;
import colibriui.core.Component;

/** Punto de estado de 8dp con glow del mismo color. */
public record StatusDotNode(Color color) implements Component {
    public StatusDotNode { Objects.requireNonNull(color, "color"); }
}
