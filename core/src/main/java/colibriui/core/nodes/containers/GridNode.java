package colibriui.core.nodes.containers;

import java.util.List;

import colibriui.core.Component;

/** Grid de N columnas con scroll vertical. MVP: filas de LinearLayout dentro de ScrollView. */
public record GridNode(int columns, List<Component> children) implements Component {
    public GridNode {
        if (columns < 1) throw new IllegalArgumentException("columns debe ser >= 1: " + columns);
        children = Component.copyOfChildren(children);
    }
}
