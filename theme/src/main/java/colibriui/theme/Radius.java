package colibriui.theme;

/**
 * Escala de radios de esquina (dp). La consistencia visual nace de la
 * restriccion: usa solo estos valores, nunca numeros sueltos.
 */
public interface Radius {
    double XS = 4;        // chips pequenos, tags
    double SM = 8;        // inputs, botones
    double MD = 12;       // cards pequenos
    double LG = 16;       // cards principales
    double XL = 24;       // bottom sheets, dialogs
    double FULL = 999;    // pills, avatares, FABs
}
