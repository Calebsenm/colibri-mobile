package colibriui.core.nodes.feedback;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Brujula: aguja y puntos cardinales segun el rumbo (State en grados 0..360). */
public record CompassNode(State<Double> heading, double sizeDp) implements Component {
    public CompassNode { Objects.requireNonNull(heading, "heading"); }
}
