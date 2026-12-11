package colibriui.core.nodes.containers;

import java.util.List;

import colibriui.core.Component;

/** Ruta de navegacion con separador ›; el ultimo tramo va en negrita. */
public record BreadcrumbNode(List<String> path) implements Component {
    public BreadcrumbNode { path = List.copyOf(path); }
}
