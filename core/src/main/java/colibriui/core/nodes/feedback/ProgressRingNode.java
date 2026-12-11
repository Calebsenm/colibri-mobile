package colibriui.core.nodes.feedback;

import colibriui.core.Component;

/** Anillo de progreso circular con porcentaje centrado. progress en [0,1] (se clampea). */
public record ProgressRingNode(double progress, double sizeDp) implements Component {}
