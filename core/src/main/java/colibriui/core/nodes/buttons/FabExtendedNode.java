package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.Glyph;

/** FAB extendido: pill con icono + etiqueta (radio FULL). Glyph manda sobre iconRes si != null. */
public record FabExtendedNode(int iconRes, String label, Runnable action, Glyph glyph) implements Component {
    public FabExtendedNode { Objects.requireNonNull(label, "label"); }
}
