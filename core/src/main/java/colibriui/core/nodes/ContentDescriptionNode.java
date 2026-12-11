package colibriui.core.nodes;

import java.util.Objects;

import colibriui.core.Component;

/** Etiqueta de accesibilidad (contentDescription) para lectores de pantalla. */
public record ContentDescriptionNode(Component child, String label) implements Component {
    public ContentDescriptionNode {
        Objects.requireNonNull(child, "child");
        Objects.requireNonNull(label, "label");
    }
}
