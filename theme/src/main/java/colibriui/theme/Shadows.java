package colibriui.theme;

/** Sombras suaves predefinidas (blur alto, opacidad baja 8%-16%). */
public interface Shadows {
    Shadow SOFT = new Shadow(4, 8, 0.08);     // cards sutiles (elevacion resultante: 4dp)
    Shadow MEDIUM = new Shadow(8, 24, 0.12);  // cards destacados
    Shadow STRONG = new Shadow(16, 40, 0.16); // modales
    Shadow GLOW = new Shadow(0, 24, 0.24);    // FABs y elementos que "brillan"
}
