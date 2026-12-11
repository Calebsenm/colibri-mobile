package colibriui.core.nodes.containers;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Panel inferior sobre backdrop (tocar fuera cierra). Pensado para Stack: ocupa todo y se ancla abajo. */
public record BottomSheetNode(List<Component> children, State<Boolean> open) implements Component {
    public BottomSheetNode {
        Objects.requireNonNull(open, "open");
        children = Component.copyOfChildren(children);
    }
}
