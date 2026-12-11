package colibriui.core.nodes.feedback;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Estrellas interactivas enlazadas a un State<Integer> (1..max; tocar la misma estrella baja a esa). */
public record RatingInputNode(State<Integer> state, int max) implements Component {
    public RatingInputNode {
        Objects.requireNonNull(state, "state");
        if (max < 1) throw new IllegalArgumentException("max debe ser >= 1");
    }
}
