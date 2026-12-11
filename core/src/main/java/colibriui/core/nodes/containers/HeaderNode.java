package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Barra superior con titulo (Toolbar nativa). Solo como primer argumento de Screen. */
public record HeaderNode(String title) implements Component {
    public HeaderNode { Objects.requireNonNull(title, "title"); }
}
