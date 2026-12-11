package colibriui.core.nodes.layout;

import colibriui.core.Component;

/**
 * Hace que un hijo ocupe el espacio restante en un Row/Column (weight).
 * Solo valido como hijo directo de Row o Column: el renderer padre le
 * asigna los LayoutParams correctos segun su orientacion.
 */
public record ExpandedNode(Component child, int flex) implements Component {}
