package colibriui.core.nodes.containers;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.Gradient;

/** Card con fondo degradado de 2 paradas (defecto en UI: OCEAN). */
public record GradientCardNode(List<Component> children, Gradient gradient) implements Component {
    public GradientCardNode {
        children = Component.copyOfChildren(children);
        Objects.requireNonNull(gradient, "gradient");
    }
}
