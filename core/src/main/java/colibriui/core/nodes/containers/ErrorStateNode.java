package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.Glyph;

/** Estado de error: como EmptyState pero en rojo y con accion de reintento. Glyph manda sobre iconRes. */
public record ErrorStateNode(int iconRes, String title, String subtitle, Runnable retryAction, Glyph glyph) implements Component {
    public ErrorStateNode {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(subtitle, "subtitle");
    }
}
