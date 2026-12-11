package colibriui.core.nodes.feedback;

import colibriui.core.Component;

/** Estrellas de valoracion (solo lectura): value de 0..max, doradas las llenas. */
public record RatingNode(int value, int max) implements Component {
    public RatingNode {
        if (max < 1) throw new IllegalArgumentException("max debe ser >= 1");
    }
}
