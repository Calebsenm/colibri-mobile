package colibriui.core.nodes;

import colibriui.core.Component;

/** Wrapper de accion tactil: cualquier componente + onClick. */
public record ClickableNode(Component child, Runnable action) implements Component {}
