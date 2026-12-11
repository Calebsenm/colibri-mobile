package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Component;

/** Envuelve un componente con una micro-animacion (fadeIn, slideUp, scaleIn, press, shimmer). */
public record AnimNode(Component child, AnimKind kind, long durationMs) implements Component {
    public AnimNode {
        Objects.requireNonNull(child, "child");
        Objects.requireNonNull(kind, "kind");
    }
}
