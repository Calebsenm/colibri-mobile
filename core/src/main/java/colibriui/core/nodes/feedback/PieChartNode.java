package colibriui.core.nodes.feedback;

import java.util.List;

import colibriui.core.Color;
import colibriui.core.Component;

/** Grafico circular (pie) con segmentos que crecen animados. */
public record PieChartNode(List<Double> values, List<Color> colors, double sizeDp) implements Component {
    public PieChartNode {
        values = List.copyOf(values);
        colors = List.copyOf(colors);
    }
}
