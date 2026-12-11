package colibriui.core.nodes.containers;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Barra de tabs + pantalla del tab seleccionado. bottomBar=true = abajo (BottomNav); false = arriba (TopTabs). */
public record TabsNode(List<Tab> tabs, State<Integer> selected, boolean bottomBar) implements Component {
    public TabsNode {
        Objects.requireNonNull(selected, "selected");
        tabs = List.copyOf(tabs);
        if (tabs.isEmpty()) throw new IllegalArgumentException("TabsNode requiere al menos un tab");
    }
}
