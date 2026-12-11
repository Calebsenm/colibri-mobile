package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;

/** SVG vectorial desde assets. MVP: placeholder (sin rasterizador SVG todavia; ver docs/diseno.md). */
public record SvgNode(String asset) implements Component {
    public SvgNode { Objects.requireNonNull(asset, "asset"); }
}
