package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;

/** Etiqueta compacta con fondo redondeado (filtros, tags). {@code onClose} nullable = sin boton x. */
public record ChipNode(String label, Runnable onClose) implements Component {
    public ChipNode { Objects.requireNonNull(label, "label"); }
}
