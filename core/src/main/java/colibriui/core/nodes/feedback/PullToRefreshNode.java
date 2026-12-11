package colibriui.core.nodes.feedback;

import java.util.Objects;

import colibriui.core.Component;

/** Gesto "tirar para refrescar" alrededor de un hijo. MVP: renderiza el hijo (SwipeRefreshLayout es androidx; ver docs). */
public record PullToRefreshNode(Component child, Runnable onRefresh) implements Component {
    public PullToRefreshNode {
        Objects.requireNonNull(child, "child");
        Objects.requireNonNull(onRefresh, "onRefresh");
    }
}
