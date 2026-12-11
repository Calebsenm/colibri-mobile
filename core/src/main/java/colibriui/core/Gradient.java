package colibriui.core;

import java.util.Objects;

/** Gradiente lineal de 2 paradas (recomendado: colores relacionados, nunca 3+ que compitan). */
public record Gradient(Color start, Color end) {
    public Gradient {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
    }

    public static Gradient of(String startHex, String endHex) {
        return new Gradient(Color.hex(startHex), Color.hex(endHex));
    }
}
