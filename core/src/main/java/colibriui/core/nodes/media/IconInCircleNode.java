package colibriui.core.nodes.media;

import colibriui.core.Color;
import colibriui.core.Component;
import colibriui.core.Glyph;

/** Icono dentro de un circulo de color suave (fondo al 15%). {@code color} nullable = primario. Glyph manda sobre iconRes. */
public record IconInCircleNode(int iconRes, Color color, double sizeDp, Glyph glyph) implements Component {}
