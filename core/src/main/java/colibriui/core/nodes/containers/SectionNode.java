package colibriui.core.nodes.containers;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;

/** Seccion con titulo + contenido: equivale a Column(Subheading(title), children...). */
public record SectionNode(String title, List<Component> children) implements Component {
    public SectionNode {
        Objects.requireNonNull(title, "title");
        children = Component.copyOfChildren(children);
    }
}
