package colibriui.core.nodes.feedback;

import colibriui.core.Color;
import colibriui.core.Component;

/** Waveform de audio animada (barras vivas). {@code color} nullable = primario. */
public record WaveformNode(double heightDp, Color color) implements Component {}
