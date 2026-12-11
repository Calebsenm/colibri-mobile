package colibriui.core.nodes.containers;

import colibriui.core.Component;
import colibriui.core.Glyph;

/**
 * Imagen circular de usuario. Prioridad: url (asset) &gt; glyph &gt; iconRes &gt; icono de contacto.
 * sizeDp&lt;=0 = 48dp.
 */
public record AvatarNode(String url, int iconRes, double sizeDp, Glyph glyph) implements Component {}
