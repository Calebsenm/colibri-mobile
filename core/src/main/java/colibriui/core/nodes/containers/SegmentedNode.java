package colibriui.core.nodes.containers;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Control segmentado (estilo iOS): track suave + pill seleccionado blanco. 2-4 opciones tipicas. */
public record SegmentedNode(List<String> options, State<Integer> selected) implements Component {
    public SegmentedNode {
        Objects.requireNonNull(selected, "selected");
        options = List.copyOf(options);
        if (options.isEmpty()) throw new IllegalArgumentException("SegmentedNode requiere opciones");
    }
}
