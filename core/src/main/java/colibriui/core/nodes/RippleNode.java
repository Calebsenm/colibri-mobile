package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Color;
import colibriui.core.Component;

/** Efecto ripple de material al pulsar el hijo (color nullable = color primario del sistema). */
public record RippleNode(Component child, Color color) implements Component {
    public RippleNode { Objects.requireNonNull(child, "child"); }
}
