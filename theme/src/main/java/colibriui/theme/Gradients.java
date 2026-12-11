package colibriui.theme;

import colibriui.core.Gradient;

/**
 * Gradientes predefinidos de 2 paradas con colores relacionados
 * (calido/calido, frio/frio). Nunca 3+ colores que compitan.
 */
public interface Gradients {
    Gradient SUNSET = Gradient.of("#FF6B6B", "#FFA07A"); // calido
    Gradient OCEAN  = Gradient.of("#4ECDC4", "#44A08D"); // fresco
    Gradient NIGHT  = Gradient.of("#2C3E50", "#4CA1AF"); // profundo
    Gradient AURORA = Gradient.of("#667EEA", "#764BA2"); // vibrante
    Gradient PEACH  = Gradient.of("#FFB88C", "#DE6262"); // suave
    Gradient MINT   = Gradient.of("#00B09B", "#96C93D"); // natural
}
