package colibriui.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import colibriui.core.Alignment;
import colibriui.core.Style;

class ThemeTest {

    @AfterEach
    void resetTheme() { Themes.reset(); }

    @Test
    void defaultTokensMatchDesign() {
        Theme theme = Theme.DEFAULT;
        assertEquals(48.0, theme.display().fontSize());
        assertEquals(28.0, theme.h1().fontSize());
        assertEquals(Alignment.CENTER, theme.h1().align());
        assertTrue(theme.h1().isBold());
        assertEquals(Colors.INDIGO, theme.header().background());
        assertEquals(16.0, theme.card().padding().left());
        assertEquals(16.0, theme.card().radius()); // Radius.LG
    }

    @Test
    void subclassOverridesTokens() {
        Theme custom = new Theme() {
            @Override public Style h1() { return StyleBuilders.font(32, true, Alignment.CENTER); }
        };
        assertEquals(32.0, custom.h1().fontSize());
        // El resto de tokens siguen siendo los de por defecto.
        assertEquals(16.0, custom.body().fontSize());
    }

    @Test
    void darkThemeOverridesTokens() {
        Theme dark = Theme.dark();
        assertEquals(colibriui.core.Color.hex("#121212"), dark.screen().background());
        assertEquals(colibriui.core.Color.hex("#E8E8E8"), dark.body().color());
        assertEquals(colibriui.core.Color.hex("#1E1E1E"), dark.card().background());
    }

    @Test
    void setAutoRespectsExplicitTheme() {
        Theme custom = new Theme();
        Themes.set(custom);
        boolean applied = Themes.setAuto(Theme.dark());
        assertEquals(false, applied);
        assertSame(custom, Themes.current());
    }

    @Test
    void designTokensHaveScaleValues() {
        assertEquals(4.0, Space.XS);
        assertEquals(48.0, Space.HUGE);
        assertEquals(999.0, Radius.FULL);
        assertEquals(16.0, Radius.LG);
        assertEquals(8.0, ElevationScale.LG);
        assertEquals(colibriui.core.Color.hex("#4ECDC4"), Gradients.OCEAN.start());
        assertEquals(4.0, Shadows.SOFT.toElevationDp()); // blur 8 / 2
    }

    @Test
    void themesRegistryHoldsCurrentTheme() {
        assertSame(Theme.DEFAULT, Themes.current());
        Theme custom = new Theme();
        Themes.set(custom);
        assertSame(custom, Themes.current());
    }
}
