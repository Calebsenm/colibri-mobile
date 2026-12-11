package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Envuelve un componente con una insignia en la esquina (notificaciones, contadores). */
public record BadgeNode(Component child, String label) implements Component {
    public BadgeNode {
        Objects.requireNonNull(child, "child");
        Objects.requireNonNull(label, "label");
    }
}
