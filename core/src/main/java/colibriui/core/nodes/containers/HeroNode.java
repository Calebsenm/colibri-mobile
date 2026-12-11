package colibriui.core.nodes.containers;

import java.util.Objects;

import colibriui.core.Component;

/** Cabecera grande (header detras, body encima) con altura fija y velo degradado inferior. */
public record HeroNode(Component header, Component body, double heightDp) implements Component {
    public HeroNode {
        Objects.requireNonNull(header, "header");
        Objects.requireNonNull(body, "body");
    }
}
