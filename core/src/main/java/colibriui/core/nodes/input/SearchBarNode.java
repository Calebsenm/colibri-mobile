package colibriui.core.nodes.input;

import java.util.Objects;
import java.util.function.Consumer;

import colibriui.core.Component;

/** Barra de busqueda con debounce de 300ms (callback, no State). */
public record SearchBarNode(String placeholder, Consumer<String> onQuery) implements Component {
    public SearchBarNode {
        Objects.requireNonNull(placeholder, "placeholder");
        Objects.requireNonNull(onQuery, "onQuery");
    }
}
