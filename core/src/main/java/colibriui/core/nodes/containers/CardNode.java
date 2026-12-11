package colibriui.core.nodes.containers;

import java.util.List;

import colibriui.core.Component;

/** Tarjeta elevada con esquinas redondeadas que agrupa contenido relacionado. */
public record CardNode(List<Component> children) implements Component {
    public CardNode { children = Component.copyOfChildren(children); }
}
