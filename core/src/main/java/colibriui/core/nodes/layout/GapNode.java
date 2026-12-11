package colibriui.core.nodes.layout;

import colibriui.core.Component;

/** Espacio explicito de {@code dp} entre elementos (equivale a SizedBox). */
public record GapNode(double dp) implements Component {}
