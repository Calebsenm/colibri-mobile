package colibriui.core.nodes.feedback;

import java.util.List;

import colibriui.core.Color;
import colibriui.core.Component;

/** Grafico de barras con crecimiento animado (stagger). {@code color} nullable = primario. */
public record BarChartNode(List<Double> values, Color color, double heightDp) implements Component {
    public BarChartNode { values = List.copyOf(values); }
}
