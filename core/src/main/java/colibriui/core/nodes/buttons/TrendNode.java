package colibriui.core.nodes.buttons;

import java.util.Objects;

import colibriui.core.Component;

/** Indicador de tendencia: flecha + texto coloreado segun signo (verde/rojo suaves). */
public record TrendNode(String text, boolean positive) implements Component {
    public TrendNode { Objects.requireNonNull(text, "text"); }
}
