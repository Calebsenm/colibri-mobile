package colibriui.core.nodes.buttons;

import colibriui.core.Component;
import colibriui.core.Glyph;

/** Floating Action Button circular. {@code action} nullable. Glyph manda sobre iconRes si != null. */
public record FabNode(int iconRes, Runnable action, Glyph glyph) implements Component {}
