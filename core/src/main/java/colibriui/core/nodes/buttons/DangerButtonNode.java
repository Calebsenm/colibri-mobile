package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;

/** Accion destructiva/negativa (fondo rojo). {@code action} nullable. */
public record DangerButtonNode(String label, Runnable action) implements Component {
    public DangerButtonNode { Objects.requireNonNull(label, "label"); }
}
