package colibriui.theme;

import java.util.Objects;

/** Registro del tema activo de la app (ver {@link Theme}). */
final class ThemesHolder {
    private ThemesHolder() {}
    static volatile Theme current = Theme.DEFAULT;
    static volatile boolean explicit; // true si la app registro su tema con set()
}

/**
 * Acceso al tema activo. Los widgets lo usan internamente; la app solo
 * llama a {@link #set(Theme)} una vez, antes de crear la actividad.
 */
public final class Themes {
    private Themes() {}

    public static Theme current() { return ThemesHolder.current; }

    /** Registra el tema de la app. Llamar en {@code MainActivity.onCreate} ANTES de {@code super.onCreate(b)}. */
    public static void set(Theme theme) {
        ThemesHolder.current = Objects.requireNonNull(theme, "theme");
        ThemesHolder.explicit = true;
    }

    /**
     * Aplica un tema solo si la app no registro uno propio. Lo usa
     * AndroidHost para el modo oscuro automatico del sistema.
     * Devuelve true si aplico el tema.
     */
    public static boolean setAuto(Theme theme) {
        if (ThemesHolder.explicit) return false;
        ThemesHolder.current = Objects.requireNonNull(theme, "theme");
        return true;
    }

    /** true si la app registro un tema explicitamente con {@link #set(Theme)}. */
    public static boolean isExplicit() { return ThemesHolder.explicit; }

    /** Vuelve al tema por defecto del framework. */
    public static void reset() {
        ThemesHolder.current = Theme.DEFAULT;
        ThemesHolder.explicit = false;
    }
}
