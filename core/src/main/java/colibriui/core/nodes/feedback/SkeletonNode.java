package colibriui.core.nodes.feedback;

import colibriui.core.Component;

/** Placeholder con shimmer mientras carga contenido. widthDp<=0 o heightDp<=0 = MATCH_PARENT en ese eje. */
public record SkeletonNode(double widthDp, double heightDp, double radiusDp) implements Component {}
