package colibriui.core.nodes.containers;

import java.util.List;
import java.util.function.Function;

import colibriui.core.Component;

/**
 * Lista virtualizada para listas grandes. MVP: se renderiza como columna
 * con scroll; la virtualizacion real requiere RecyclerView (androidx),
 * queda como siguiente iteracion (ver docs/diseno.md).
 */
public record LazyListNode(List<?> items, Function<Object, Component> renderer) implements Component {
    public LazyListNode { items = List.copyOf(items); }
}
