package __PACKAGE__;

import static colibriui.theme.Colors.*;
import static colibriui.theme.StyleBuilders.*;

import colibriui.core.Alignment;
import colibriui.core.Color;
import colibriui.core.Style;
import colibriui.theme.Theme;

/**
 * Tema especifico de la Calculadora (oscuro).
 * Sobreescribe solo los tokens que necesita; anade los propios de la app
 * (result, expression, keyNumber...) como metodos extra sobre Theme.
 *
 * Nota colibriUI: los tokens son metodos sobreescribibles de la clase
 * Theme (una interfaz con constantes no admite override en Java).
 * Esta instancia se registra en MainActivity via Themes.set(...).
 */
public final class AppTheme extends Theme {

    // --- Pantalla: fondo casi negro, estilo calculadora moderna ---
    @Override
    public Style screen() {
        return Style.empty().bg(Color.hex("#1B1B1B"));
    }

    // --- Header: barra superior neutra negra ---
    @Override
    public Style header() {
        return bg(Color.hex("#000000")).pad(20);
    }

    // --- Display: expresion pequena y resultado gigante, alineados a la derecha ---
    public Style expression() {
        return font(18, false, Alignment.END).fg(GRAY_LIGHT);
    }

    public Style result() {
        return font(48, true, Alignment.END).fg(WHITE);
    }

    // --- Teclas ---
    private Style keyBase() {
        return font(24, true, Alignment.CENTER).fg(WHITE).round(16).pad(12);
    }

    public Style keyNumber() { return keyBase().bg(Color.hex("#2C2C2C")); }
    public Style keyOp()     { return keyBase().bg(INDIGO); }
    public Style keyAction() { return keyBase().bg(GRAY).fg(BLACK); }
    public Style keyEquals() { return keyBase().bg(GREEN); }
}
