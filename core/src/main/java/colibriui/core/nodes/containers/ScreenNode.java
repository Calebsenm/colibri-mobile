package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Raiz de una pantalla: header arriba + cuerpo que ocupa el resto (equivalente a Scaffold). */
public record ScreenNode(Component header, Component body) implements Component {
    public ScreenNode {
        Objects.requireNonNull(header, "header");
        Objects.requireNonNull(body, "body");
    }
}
