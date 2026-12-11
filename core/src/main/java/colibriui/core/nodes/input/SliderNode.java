package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Control deslizante entre min y max con paso opcional (step = 0/1 -> continuo en el renderer). */
public record SliderNode(double min, double max, double step, State<Double> state) implements Component {
    public SliderNode {
        Objects.requireNonNull(state, "state");
        if (max < min) throw new IllegalArgumentException("max (" + max + ") < min (" + min + ")");
    }
}
