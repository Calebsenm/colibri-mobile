package colibriui.core.nodes.feedback;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Velo de carga (negro 40% + spinner blanco) sobre un contenido, segun el State. */
public record LoadingOverlayNode(Component child, State<Boolean> loading) implements Component {
    public LoadingOverlayNode {
        Objects.requireNonNull(child, "child");
        Objects.requireNonNull(loading, "loading");
    }
}
