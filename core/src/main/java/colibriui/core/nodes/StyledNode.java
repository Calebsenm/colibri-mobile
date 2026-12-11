package colibriui.core.nodes;

import colibriui.core.Component;
import colibriui.core.Style;

/** Wrapper de estilo: aplica {@code style} a la vista renderizada de {@code child}. */
public record StyledNode(Component child, Style style) implements Component {}
