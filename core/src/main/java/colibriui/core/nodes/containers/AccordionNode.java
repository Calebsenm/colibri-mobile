package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Seccion colapsable: cabecera con chevron que rota y contenido visible segun el State. */
public record AccordionNode(String title, Component content, State<Boolean> expanded) implements Component {
    public AccordionNode {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(expanded, "expanded");
    }
}
