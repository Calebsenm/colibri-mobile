package colibriui.core.nodes.input;

import java.util.Objects;
import java.util.function.Consumer;

import colibriui.core.Component;

/**
 * Barra de busqueda con debounce de 300ms (callback, no State).
 * La igualdad excluye {@code onQuery} a proposito: los lambdas se recrean
 * en cada build, y la vista cacheada debe seguir siendo la misma (el
 * renderer lee siempre el callback vigente de un holder por placeholder).
 */
public record SearchBarNode(String placeholder, Consumer<String> onQuery) implements Component {
    public SearchBarNode {
        Objects.requireNonNull(placeholder, "placeholder");
        Objects.requireNonNull(onQuery, "onQuery");
    }

    @Override public boolean equals(Object o) {
        return o instanceof SearchBarNode other && placeholder.equals(other.placeholder);
    }

    @Override public int hashCode() {
        return placeholder.hashCode();
    }
}
