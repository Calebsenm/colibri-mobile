package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Component;

/** Wrapper de estado deshabilitado: atenuia y desactiva el subarbol. */
public record DisabledNode(Component child, boolean isDisabled) implements Component {
    public DisabledNode { Objects.requireNonNull(child, "child"); }
}
