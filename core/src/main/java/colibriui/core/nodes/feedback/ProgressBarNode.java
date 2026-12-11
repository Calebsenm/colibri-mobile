package colibriui.core.nodes.feedback;

import colibriui.core.Component;

/** Barra de progreso horizontal determinada. {@code progress} en [0.0, 1.0] (se clampea en el renderer). */
public record ProgressBarNode(double progress) implements Component {}
