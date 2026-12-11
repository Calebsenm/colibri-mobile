package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Component;

/** Elige entre dos contenidos con fade cruzado segun showFirst (MVP por rebuild). */
public record AnimatedCrossfadeNode(Component first, Component second, boolean showFirst) implements Component {
    public AnimatedCrossfadeNode {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
    }
}
