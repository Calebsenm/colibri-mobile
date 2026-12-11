package colibriui.core.nodes.containers;

import java.util.List;

import colibriui.core.Component;

/** Menu lateral deslizante. MVP: columna vertical (sin gesto de swipe todavia; ver docs/diseno.md). */
public record DrawerNode(List<Component> children) implements Component {
    public DrawerNode { children = Component.copyOfChildren(children); }
}
