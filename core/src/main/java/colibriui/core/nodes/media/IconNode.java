package colibriui.core.nodes.media;

import colibriui.core.Color;
import colibriui.core.Component;
import colibriui.core.Glyph;

/** Icono con tamano en dp. Fuente: glyph predefinido (si != null) o recurso drawable. */
public record IconNode(int iconRes, double sizeDp, Glyph glyph, Color color) implements Component {}
