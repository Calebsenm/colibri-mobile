package colibriui.core.nodes.layout;

import colibriui.core.Component;

/** Centra un unico hijo en el espacio disponible (FrameLayout + Gravity.CENTER). */
public record CenterNode(Component child) implements Component {}
