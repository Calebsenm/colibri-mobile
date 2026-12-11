package colibriui.core.nodes.feedback;

import colibriui.core.Component;

/** Spinner de carga con mensaje opcional (nullable). */
public record LoadingNode(String message) implements Component {}
