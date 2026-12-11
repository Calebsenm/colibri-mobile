package colibriui.core.nodes.layout;

import java.util.List;

import colibriui.core.Component;

/** Apila hijos verticalmente (LinearLayout VERTICAL). */
public record ColumnNode(List<Component> children) implements Component {
    public ColumnNode { children = Component.copyOfChildren(children); }
}
