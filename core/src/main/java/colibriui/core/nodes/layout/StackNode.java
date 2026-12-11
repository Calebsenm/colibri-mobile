package colibriui.core.nodes.layout;

import java.util.List;

import colibriui.core.Component;

/** Superpone hijos en el mismo espacio, z-order = orden de declaracion (FrameLayout). */
public record StackNode(List<Component> children) implements Component {
    public StackNode { children = Component.copyOfChildren(children); }
}
