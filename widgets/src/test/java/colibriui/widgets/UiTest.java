package colibriui.widgets;

import static colibriui.widgets.UI.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import colibriui.core.Component;
import colibriui.core.State;
import colibriui.core.nodes.StyledNode;
import colibriui.core.nodes.buttons.DangerButtonNode;
import colibriui.core.nodes.buttons.PrimaryButtonNode;
import colibriui.core.nodes.containers.ScreenNode;
import colibriui.core.nodes.input.ToggleNode;
import colibriui.core.nodes.layout.ColumnNode;
import colibriui.core.nodes.layout.GapNode;
import colibriui.core.nodes.layout.RowNode;
import colibriui.core.nodes.text.BodyNode;
import colibriui.core.nodes.text.DisplayNode;
import colibriui.core.nodes.buttons.PillNode;
import colibriui.core.nodes.buttons.TrendNode;
import colibriui.core.nodes.containers.CardNode;
import colibriui.core.nodes.containers.GradientCardNode;
import colibriui.core.nodes.containers.SegmentedNode;
import colibriui.core.nodes.text.HeadingNode;
import colibriui.theme.Colors;
import colibriui.theme.Theme;
import colibriui.theme.Themes;

class UiTest {

    @AfterEach
    void resetTheme() { Themes.reset(); }

    @Test
    void headingAppliesThemeH1() {
        Component c = Heading("Titulo");
        StyledNode styled = assertInstanceOf(StyledNode.class, c);
        HeadingNode node = assertInstanceOf(HeadingNode.class, styled.child());
        assertEquals("Titulo", node.text());
        assertEquals(28.0, styled.style().fontSize());
        assertTrue(styled.style().isBold());
    }

    @Test
    void headingWithColorVariantKeepsTextAndColor() {
        StyledNode styled = assertInstanceOf(StyledNode.class, Heading("Error", Colors.RED));
        HeadingNode node = (HeadingNode) styled.child();
        assertEquals(Colors.RED, node.color());
    }

    @Test
    void displayCarriesColor() {
        StyledNode styled = assertInstanceOf(StyledNode.class, Display("42", Colors.INDIGO));
        DisplayNode node = (DisplayNode) styled.child();
        assertEquals("42", node.text());
        assertEquals(Colors.INDIGO, node.color());
        assertEquals(48.0, styled.style().fontSize());
    }

    @Test
    void columnAndRowCollectVarargs() {
        ColumnNode col = assertInstanceOf(ColumnNode.class, Column(Body("a"), Body("b")));
        assertEquals(2, col.children().size());
        RowNode row = assertInstanceOf(RowNode.class, Row(Gap(16)));
        assertInstanceOf(GapNode.class, row.children().get(0));
    }

    @Test
    void buttonsAreBareNodesWithLabelAndAction() {
        assertInstanceOf(DangerButtonNode.class, Danger("Borrar", () -> { }));
        assertInstanceOf(PrimaryButtonNode.class, Primary("Guardar", () -> { }));
    }

    @Test
    void screenWrapsHeaderAndBody() {
        StyledNode styled = assertInstanceOf(StyledNode.class, Screen(Header("Mi App"), Body("cuerpo")));
        ScreenNode screen = assertInstanceOf(ScreenNode.class, styled.child());
        assertEquals("Mi App", ((colibriui.core.nodes.containers.HeaderNode) unwrapHeader(screen)).title());
        assertTrue(unwrap(screen.body()) instanceof BodyNode);
    }

    private Component unwrapHeader(ScreenNode screen) {
        // Header() aplica el token de tema: StyledNode(HeaderNode)
        return unwrap(screen.header());
    }

    private Component unwrap(Component c) {
        return c instanceof StyledNode sn ? sn.child() : c;
    }

    @Test
    void toggleBindsState() {
        State<Boolean> notifications = State.of(true);
        ToggleNode node = assertInstanceOf(ToggleNode.class, Toggle("Notificaciones", notifications));
        assertTrue(node.state() == notifications);
    }

    @Test
    void customThemeChangesWidgetStyles() {
        Themes.set(new Theme() {
            @Override public colibriui.core.Style h1() {
                return colibriui.theme.StyleBuilders.font(40, true);
            }
        });
        StyledNode styled = assertInstanceOf(StyledNode.class, Heading("Grande"));
        assertEquals(40.0, styled.style().fontSize());
    }

    @Test
    void pillAndTrendAreNodesWithSemantics() {
        PillNode pill = assertInstanceOf(PillNode.class, Pill("Nuevo", Colors.INDIGO));
        assertEquals("Nuevo", pill.label());
        TrendNode up = assertInstanceOf(TrendNode.class, Trend("+12%"));
        assertTrue(up.positive());
        TrendNode down = assertInstanceOf(TrendNode.class, Trend("-3%"));
        assertEquals(false, down.positive());
    }

    @Test
    void gradientCardDefaultsToOcean() {
        GradientCardNode node = assertInstanceOf(GradientCardNode.class, GradientCard(Body("x")));
        assertEquals(colibriui.theme.Gradients.OCEAN, node.gradient());
    }

    @Test
    void statCardComposesACard() {
        StyledNode styled = assertInstanceOf(StyledNode.class, StatCard("1,248", "Visitantes", "+12%", 0));
        assertInstanceOf(CardNode.class, styled.child());
    }

    @Test
    void segmentedCarriesOptionsAndState() {
        State<Integer> sel = State.of(1);
        SegmentedNode node = assertInstanceOf(SegmentedNode.class,
            Segmented(java.util.List.of("Día", "Mes"), sel));
        assertEquals(2, node.options().size());
        assertEquals(1, node.selected().get());
    }

    @Test
    void animationModifiersWrapInAnimNode() {
        Component c = Body("hola").fadeIn().press();
        // press() envuelve a fadeIn(): AnimNode(AnimNode(Body))
        colibriui.core.nodes.AnimNode outer = assertInstanceOf(colibriui.core.nodes.AnimNode.class, c);
        assertEquals(colibriui.core.nodes.AnimKind.PRESS, outer.kind());
        assertInstanceOf(colibriui.core.nodes.AnimNode.class, outer.child());
    }

    @Test
    void glyphOverloadsProduceGlyphNodes() {
        colibriui.core.nodes.media.IconNode icon = assertInstanceOf(
            colibriui.core.nodes.media.IconNode.class, Icon(colibriui.core.Glyph.HOME));
        assertEquals(colibriui.core.Glyph.HOME, icon.glyph());
        colibriui.core.nodes.containers.Tab tab = Tab(colibriui.core.Glyph.CHAT, "Mensajes", () -> null);
        assertEquals(colibriui.core.Glyph.CHAT, tab.glyph());
        Component avatar = Avatar(colibriui.core.Glyph.PERSON, 64);
        colibriui.core.nodes.containers.AvatarNode avatarNode =
            assertInstanceOf(colibriui.core.nodes.containers.AvatarNode.class, avatar);
        assertEquals(colibriui.core.Glyph.PERSON, avatarNode.glyph());
        assertEquals(64.0, avatarNode.sizeDp());
    }

    @Test
    void bodyWithColorVariantMergesIntoStyle() {
        StyledNode styled = assertInstanceOf(StyledNode.class, Body("Error", Colors.RED));
        assertEquals(Colors.RED, styled.style().color());
        assertEquals(16.0, styled.style().fontSize());
    }
}
