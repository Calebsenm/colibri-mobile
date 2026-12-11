package colibriui.theme;

import static colibriui.theme.Colors.*;
import static colibriui.theme.StyleBuilders.*;

import java.util.Objects;

import colibriui.core.Alignment;
import colibriui.core.Style;

/**
 * Tokens del tema: lo unico que el usuario personaliza en su app.
 *
 * <p>Correccion respecto al diseno original: un campo de interfaz NO se
 * puede "override" en Java, asi que los tokens son <b>metodos</b>
 * sobreescribibles de una clase. La app declara su propio tema y lo
 * registra antes de crear la actividad:
 * <pre>{@code
 * public final class AppTheme extends Theme {
 *     @Override public Style h1() { return font(32, true, Alignment.CENTER); }
 *     @Override public Style header() { return bg(INDIGO_DARK).pad(20); }
 * }
 * // en MainActivity.onCreate, antes de super.onCreate(b):
 * Themes.set(new AppTheme());
 * }</pre>
 * Los widgets leen los tokens de {@link Themes#current()} al construirse;
 * {@code .style(...)} sobre un componente reemplaza el token localmente.
 */
public class Theme {

    /** Instancia por defecto con todos los tokens del framework. */
    public static final Theme DEFAULT = new Theme();

    // --- Tipografia semantica ---
    public Style display()  { return font(48, true, Alignment.CENTER); }
    public Style h1()       { return font(28, true, Alignment.CENTER); }
    public Style h2()       { return font(22, true); }
    public Style subhead()  { return font(18, true); }
    public Style body()     { return font(16, false); }
    public Style caption()  { return font(12, false); }
    public Style label()    { return font(16, true); }

    // --- Colores con nombre (estilo de solo color de texto) ---
    public Style primary()  { return fg(INDIGO); }
    public Style danger()   { return fg(RED); }
    public Style success()  { return fg(GREEN); }
    public Style muted()    { return fg(GRAY); }

    // --- Contenedores ---
    public Style screen()   { return bg(WHITE); }
    public Style card()     { return bg(WHITE).pad(Space.LG).round(Radius.LG).elevation(Shadows.SOFT.toElevationDp()); }
    public Style header()   { return bg(INDIGO).pad(16); }
    public Style content()  { return pad(16); }
    public Style item()     { return pad(12, 16); }
    public Style list()     { return pad(8, 0); }
    public Style chip()     { return bg(GRAY_LIGHT).pad(8, 12).round(16); }

    /**
     * Variante oscura completa del tema por defecto. AndroidHost la aplica
     * automaticamente cuando el sistema esta en modo noche y la app no
     * registro un tema propio (ver Themes#setAuto). Tambien puedes usarla
     * explicitamente: {@code Themes.set(Theme.dark())} o extenderla.
     */
    public static Theme dark() {
        return new Theme() {
            private final colibriui.core.Color bgDark = colibriui.core.Color.hex("#121212");
            private final colibriui.core.Color cardDark = colibriui.core.Color.hex("#1E1E1E");
            private final colibriui.core.Color textLight = colibriui.core.Color.hex("#E8E8E8");

            @Override public Style display()  { return font(48, true, Alignment.CENTER).fg(textLight); }
            @Override public Style h1()       { return font(28, true, Alignment.CENTER).fg(textLight); }
            @Override public Style h2()       { return font(22, true).fg(textLight); }
            @Override public Style subhead()  { return font(18, true).fg(textLight); }
            @Override public Style body()     { return font(16, false).fg(textLight); }
            @Override public Style caption()  { return font(12, false).fg(GRAY); }
            @Override public Style label()    { return font(16, true).fg(textLight); }
            @Override public Style muted()    { return fg(GRAY); }
            @Override public Style screen()   { return bg(bgDark); }
            @Override public Style card()     { return bg(cardDark).pad(Space.LG).round(Radius.LG).elevation(Shadows.SOFT.toElevationDp()); }
            @Override public Style header()   { return bg(colibriui.core.Color.hex("#000000")).pad(16); }
            @Override public Style chip()     { return bg(cardDark).pad(8, 12).round(16).fg(textLight); }
        };
    }
}
