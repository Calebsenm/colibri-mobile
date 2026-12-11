package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Color;
import colibriui.core.Component;

/** Etiqueta pill redondeada (radio FULL) con fondo suave color al 15%. {@code color} nullable = primario. */
public record PillNode(String label, Color color) implements Component {
    public PillNode { Objects.requireNonNull(label, "label"); }
}
