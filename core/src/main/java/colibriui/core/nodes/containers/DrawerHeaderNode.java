package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Cabecera de drawer: gradiente AURORA, avatar 64dp y textos blancos. Altura 180dp aprox. */
public record DrawerHeaderNode(String url, String name, String email) implements Component {
    public DrawerHeaderNode {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");
    }
}
