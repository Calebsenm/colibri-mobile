package colibriui.core.nodes.feedback;

import colibriui.core.Component;

/** Contador animado: cuenta desde 0 hasta target al aparecer (formato con miles). */
public record RollingCounterNode(double target, int decimals) implements Component {}
