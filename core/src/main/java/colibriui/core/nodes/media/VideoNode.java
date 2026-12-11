package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;

/** Reproductor de video embebido (VideoView nativo) desde URL. */
public record VideoNode(String url) implements Component {
    public VideoNode { Objects.requireNonNull(url, "url"); }
}
