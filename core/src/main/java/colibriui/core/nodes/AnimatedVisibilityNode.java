package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Component;

/** Muestra/oculta con fade+slide corto (MVP: la animacion de entrada se dispara en cada rebuild). */
public record AnimatedVisibilityNode(boolean visible, Component child) implements Component {
    public AnimatedVisibilityNode { Objects.requireNonNull(child, "child"); }
}
