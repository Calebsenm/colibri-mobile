package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

import java.util.List;

/**
 * Barra superior con titulo (Toolbar nativa). Solo como primer argumento de
 * Screen. {@code leading} (nullable) va a la izquierda y {@code actions} a la
 * derecha, como los slots de un AppBar de Flutter.
 */
public record HeaderNode(String title, Component leading, List<Component> actions) implements Component {
    public HeaderNode {
        Objects.requireNonNull(title, "title");
        actions = actions == null ? List.of() : List.copyOf(actions);
    }

    /** Compatibilidad: solo titulo, sin leading ni acciones. */
    public HeaderNode(String title) { this(title, null, List.of()); }
}
