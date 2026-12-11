package colibriui.core.nodes.feedback;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/**
 * Dialogo declarativo centrado, controlado por un {@code State<Boolean>}:
 * visible cuando el estado es true; tocar el scrim lo cierra si
 * {@code dismissible}. Acciones tipicas: botones de aceptar/cancelar que
 * escriben el propio estado.
 */
public record DialogNode(State<Boolean> open, String title, Component content,
                         List<Component> actions, boolean dismissible) implements Component {
    public DialogNode {
        Objects.requireNonNull(open, "open");
        Objects.requireNonNull(content, "content");
        title = title == null ? "" : title;
        actions = actions == null ? List.of() : List.copyOf(actions);
    }
}
