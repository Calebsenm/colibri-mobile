package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.Glyph;

/** Estado vacio de una lista: icono grande + titulo + subtitulo + accion opcional. Glyph manda sobre iconRes. */
public record EmptyStateNode(int iconRes, String title, String subtitle, Component action, Glyph glyph) implements Component {
    public EmptyStateNode {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(subtitle, "subtitle");
    }
}
