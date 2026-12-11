package colibriui.core.nodes.text;

import java.util.Objects;

import colibriui.core.Component;

/** Texto secundario pequeno (ayudas, timestamps, metadatos). */
public record CaptionNode(String text) implements Component {
    public CaptionNode { Objects.requireNonNull(text, "text"); }
}
