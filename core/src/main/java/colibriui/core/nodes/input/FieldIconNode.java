package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Campo de texto con icono a la izquierda y aspecto pulido (radio SM, borde, fondo suave). {@code state} nullable. */
public record FieldIconNode(int iconRes, String placeholder, State<String> state) implements Component {
    public FieldIconNode { Objects.requireNonNull(placeholder, "placeholder"); }
}
