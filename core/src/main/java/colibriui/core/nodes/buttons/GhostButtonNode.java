package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;

/** Boton sin fondo, texto con color primario. {@code action} nullable. */
public record GhostButtonNode(String label, Runnable action) implements Component {
    public GhostButtonNode { Objects.requireNonNull(label, "label"); }
}
