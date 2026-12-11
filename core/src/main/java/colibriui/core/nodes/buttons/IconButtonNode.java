package colibriui.core.nodes.buttons;

import colibriui.core.Component;
import colibriui.core.Glyph;

/** Boton cuadrado solo con icono (toolbars, headers). {@code action} nullable. Glyph manda sobre iconRes si != null. */
public record IconButtonNode(int iconRes, Runnable action, Glyph glyph) implements Component {}
