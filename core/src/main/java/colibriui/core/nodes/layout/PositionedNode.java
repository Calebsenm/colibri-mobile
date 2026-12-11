package colibriui.core.nodes.layout;

import java.util.Objects;

import colibriui.core.Component;

/**
 * Ancla un hijo de un Stack a los bordes indicados (en dp; null = sin anclar
 * a ese borde). Solo tiene efecto como hijo directo de Stack: con ambos
 * bordes opuestos definidos el hijo se estira entre ellos. Como en Flutter,
 * como mucho dos de (left, right, width) por eje; aqui el tamano lo fija el
 * propio hijo salvo estiramiento entre bordes opuestos.
 */
public record PositionedNode(Component child, Double left, Double top, Double right, Double bottom)
        implements Component {
    public PositionedNode {
        Objects.requireNonNull(child, "child");
        checkEdge("left", left); checkEdge("top", top);
        checkEdge("right", right); checkEdge("bottom", bottom);
    }

    private static void checkEdge(String name, Double v) {
        if (v != null && (!(v >= 0) || !Double.isFinite(v))) {
            throw new IllegalArgumentException(name + " debe ser finito y >= 0 dp: " + v);
        }
    }
}
