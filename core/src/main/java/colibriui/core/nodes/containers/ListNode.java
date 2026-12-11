package colibriui.core.nodes.containers;

import java.util.List;

import colibriui.core.Component;

/** Lista vertical con scroll (MVP: ScrollView + LinearLayout; para listas grandes usar LazyList). */
public record ListNode(List<Component> children) implements Component {
    public ListNode { children = Component.copyOfChildren(children); }
}
