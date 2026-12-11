package colibriui.core.nodes.media;

import java.util.List;
import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Mapa estilizado con pins (live con pulso) y clustering por proximidad. Tap en pin = State selected. */
public record MapNode(List<MapPin> pins, State<Integer> selected) implements Component {
    public MapNode {
        Objects.requireNonNull(selected, "selected");
        pins = List.copyOf(pins);
    }
}
