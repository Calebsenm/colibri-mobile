package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Component;

/** Wrapper de pulsacion larga: cualquier componente + accion al mantener pulsado. */
public record LongPressNode(Component child, Runnable action) implements Component {
    public LongPressNode { Objects.requireNonNull(child, "child"); }
}
