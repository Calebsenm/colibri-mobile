package colibriui.core.nodes.media;

import java.util.Objects;

/** Pin de mapa en coordenadas normalizadas [0,1]x[0,1]. No es un Component. */
public record MapPin(double x, double y, String label, boolean live) {
    public MapPin { Objects.requireNonNull(label, "label"); }
}
