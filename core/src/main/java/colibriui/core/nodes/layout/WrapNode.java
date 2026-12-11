package colibriui.core.nodes.layout;

import java.util.List;

import colibriui.core.Component;

/** Flujo horizontal con salto de linea cuando no cabe (tags/chips). MVP: Row con scroll horizontal. */
public record WrapNode(List<Component> children) implements Component {
    public WrapNode { children = Component.copyOfChildren(children); }
}
