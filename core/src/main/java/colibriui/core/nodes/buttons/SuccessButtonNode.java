package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;

/** Accion positiva/confirmacion (fondo verde). {@code action} nullable. */
public record SuccessButtonNode(String label, Runnable action) implements Component {
    public SuccessButtonNode { Objects.requireNonNull(label, "label"); }
}
