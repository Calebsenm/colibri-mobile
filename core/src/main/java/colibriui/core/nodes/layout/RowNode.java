package colibriui.core.nodes.layout;

import java.util.List;

import colibriui.core.Component;

/** Coloca hijos horizontalmente (LinearLayout HORIZONTAL). */
public record RowNode(List<Component> children) implements Component {
    public RowNode { children = Component.copyOfChildren(children); }
}
