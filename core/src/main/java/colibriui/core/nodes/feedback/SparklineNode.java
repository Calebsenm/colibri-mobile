package colibriui.core.nodes.feedback;

import java.util.List;

import colibriui.core.Color;
import colibriui.core.Component;

/** Mini grafico de linea sin ejes (vista personalizada con Canvas). {@code color} nullable = primario. */
public record SparklineNode(List<Double> values, Color color, double heightDp) implements Component {
    public SparklineNode { values = List.copyOf(values); }
}
