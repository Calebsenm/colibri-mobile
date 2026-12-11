package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;

/** Boton principal (fondo indigo). {@code action} nullable = sin listener. */
public record PrimaryButtonNode(String label, Runnable action) implements Component {
    public PrimaryButtonNode { Objects.requireNonNull(label, "label"); }
}
