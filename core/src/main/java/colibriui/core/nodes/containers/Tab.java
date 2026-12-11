package colibriui.core.nodes.containers;

import java.util.Objects;
import java.util.function.Supplier;

import colibriui.core.Glyph;
import colibriui.core.Screen;

/** Definicion de un tab: icono (glyph o recurso) + etiqueta + fabrica de pantalla. No es un Component. */
public record Tab(int iconRes, String label, Supplier<Screen> screen, Glyph glyph) {
    public Tab {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(screen, "screen");
    }
}
