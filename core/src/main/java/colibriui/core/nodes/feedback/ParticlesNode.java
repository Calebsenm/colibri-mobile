package colibriui.core.nodes.feedback;

import colibriui.core.Color;
import colibriui.core.Component;

/** Particulas flotantes (corazones subiendo con fisica suave). {@code color} nullable = rojo corazon. */
public record ParticlesNode(Color color, int count) implements Component {}
