package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.Glyph;

/** Fila de lista con icono a la izquierda, titulo y subtitulo (ListTile). {@code action} nullable. Glyph manda sobre iconRes. */
public record ItemNode(int iconRes, String title, String subtitle, Runnable action, Glyph glyph) implements Component {
    public ItemNode {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(subtitle, "subtitle");
    }
}
