package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;

/** Miniatura 16:9 con velo y boton de play circular centrado. */
public record VideoThumbnailNode(String url, String thumbnailUrl, Runnable onPlay) implements Component {
    public VideoThumbnailNode { Objects.requireNonNull(url, "url"); }
}
