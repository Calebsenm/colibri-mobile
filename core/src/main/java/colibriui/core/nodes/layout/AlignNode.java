package colibriui.core.nodes.layout;

import java.util.Objects;

import colibriui.core.Component;

/**
 * Alinea un unico hijo dentro del espacio disponible (como Flutter Align).
 * alignX/alignY en -1..1 (-1 = inicio, 0 = centro, 1 = fin).
 * widthFactor/heightFactor (null = expandirse a lo acotado, o envolver al
 * hijo si no hay cota) multiplican el tamano del hijo para fijar el tamano
 * de este nodo; con factor &lt; 1 el hijo desborda (sin recorte propio).
 */
public record AlignNode(Component child, double alignX, double alignY,
                        Double widthFactor, Double heightFactor) implements Component {
    public AlignNode {
        Objects.requireNonNull(child, "child");
        if (!(alignX >= -1 && alignX <= 1) || !(alignY >= -1 && alignY <= 1)) {
            throw new IllegalArgumentException(
                "alignX/alignY deben estar en [-1, 1]: " + alignX + ", " + alignY);
        }
        if (widthFactor != null && !(widthFactor > 0) || widthFactor != null && !Double.isFinite(widthFactor)) {
            throw new IllegalArgumentException("widthFactor debe ser finito y > 0: " + widthFactor);
        }
        if (heightFactor != null && !(heightFactor > 0) || heightFactor != null && !Double.isFinite(heightFactor)) {
            throw new IllegalArgumentException("heightFactor debe ser finito y > 0: " + heightFactor);
        }
    }
}
