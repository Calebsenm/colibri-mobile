package colibriui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import colibriui.core.nodes.ClickableNode;
import colibriui.core.nodes.DisabledNode;
import colibriui.core.nodes.LongPressNode;
import colibriui.core.nodes.containers.HeaderNode;
import colibriui.core.nodes.feedback.DialogNode;
import colibriui.core.nodes.media.ImageFit;
import colibriui.core.nodes.media.ImageNode;
import colibriui.core.nodes.StyledNode;
import colibriui.core.nodes.containers.GridNode;
import colibriui.core.nodes.containers.ScrollHorizontalNode;
import colibriui.core.nodes.layout.AlignNode;
import colibriui.core.nodes.layout.ColumnNode;
import colibriui.core.nodes.layout.PositionedNode;
import colibriui.core.nodes.layout.RowNode;
import colibriui.core.nodes.text.BodyNode;
import colibriui.core.nodes.text.HeadingNode;

class NodesTest {

    @Test
    void columnCopiesChildrenDefensively() {
        List<Component> mutable = new ArrayList<>();
        mutable.add(new BodyNode("uno"));
        ColumnNode column = new ColumnNode(mutable);
        mutable.add(new BodyNode("dos")); // no debe afectar al nodo ya creado
        assertEquals(1, column.children().size());
        assertThrows(UnsupportedOperationException.class, () -> column.children().add(new BodyNode("tres")));
    }

    @Test
    void nullTextIsRejected() {
        assertThrows(NullPointerException.class, () -> new HeadingNode(null, null));
        assertThrows(NullPointerException.class, () -> new BodyNode(null));
    }

    @Test
    void gridRequiresAtLeastOneColumn() {
        assertThrows(IllegalArgumentException.class, () -> new GridNode(0, List.of()));
    }

    @Test
    void componentStyleWrapsInStyledNode() {
        Component c = new BodyNode("hola").style(Style.empty().font(20));
        StyledNode styled = assertInstanceOf(StyledNode.class, c);
        assertInstanceOf(BodyNode.class, styled.child());
        assertEquals(20.0, styled.style().fontSize());
    }

    @Test
    void componentPaddingShortcut() {
        Component c = new RowNode(List.of()).padding(16);
        StyledNode styled = assertInstanceOf(StyledNode.class, c);
        assertEquals(16.0, styled.style().padding().left());
    }

    @Test
    void componentOnClickWrapsInClickableNode() {
        Component c = new BodyNode("tocame").onClick(() -> { });
        ClickableNode clickable = assertInstanceOf(ClickableNode.class, c);
        assertTrue(clickable.child() instanceof BodyNode);
    }

    @Test
    void alignValidatesRangeAndFactors() {
        Component child = new BodyNode("x");
        new AlignNode(child, -1, 1, null, null);
        assertThrows(IllegalArgumentException.class, () -> new AlignNode(child, 2, 0, null, null));
        assertThrows(IllegalArgumentException.class, () -> new AlignNode(child, 0, -1.5, null, null));
        assertThrows(IllegalArgumentException.class, () -> new AlignNode(child, 0, 0, 0.0, null));
        assertThrows(IllegalArgumentException.class, () -> new AlignNode(child, 0, 0, null, Double.NaN));
        assertThrows(NullPointerException.class, () -> new AlignNode(null, 0, 0, null, null));
    }

    @Test
    void positionedValidatesEdges() {
        Component child = new BodyNode("x");
        new PositionedNode(child, null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> new PositionedNode(child, -4.0, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new PositionedNode(child, null, Double.NaN, null, null));
        assertThrows(NullPointerException.class, () -> new PositionedNode(null, 0.0, 0.0, null, null));
    }

    @Test
    void searchBarEqualityIgnoresCallback() {
        // Clave estable de caché: el Consumer se recrea en cada build y no
        // debe cambiar la identidad del nodo (si no, la vista se recrea y
        // se pierde foco/texto al teclear).
        var a = new colibriui.core.nodes.input.SearchBarNode("Buscar", q -> { });
        var b = new colibriui.core.nodes.input.SearchBarNode("Buscar", q -> { });
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void scrollHorizontalRequiresChild() {
        assertThrows(NullPointerException.class, () -> new ScrollHorizontalNode(null));
    }

    @Test
    void alignAndPositionedRejectNonFiniteValues() {
        Component child = new BodyNode("x");
        assertThrows(IllegalArgumentException.class,
            () -> new AlignNode(child, 0, 0, Double.POSITIVE_INFINITY, null));
        assertThrows(IllegalArgumentException.class,
            () -> new PositionedNode(child, Double.POSITIVE_INFINITY, null, null, null));
    }

    @Test
    void disabledAndLongPressRejectNullChild() {
        assertThrows(NullPointerException.class, () -> new DisabledNode(null, true));
        assertThrows(NullPointerException.class, () -> new LongPressNode(null, () -> { }));
    }

    @Test
    void componentLongPressWrapsInLongPressNode() {
        Component c = new BodyNode("mantenme").longPress(() -> { });
        LongPressNode node = assertInstanceOf(LongPressNode.class, c);
        assertTrue(node.child() instanceof BodyNode);
    }

    @Test
    void dialogValidatesAndCopiesActions() {
        State<Boolean> open = State.of(false);
        Component content = new BodyNode("cuerpo");
        DialogNode dialog = new DialogNode(open, "Titulo", content, List.of(new BodyNode("OK")), true);
        assertEquals(open, dialog.open());
        assertEquals("", new DialogNode(open, null, content, null, true).title());
        assertThrows(NullPointerException.class, () -> new DialogNode(null, "t", content, List.of(), true));
        assertThrows(NullPointerException.class, () -> new DialogNode(open, "t", null, List.of(), true));
        assertThrows(UnsupportedOperationException.class,
            () -> dialog.actions().add(new BodyNode("x")));
    }

    @Test
    void componentDisabledWrapsInDisabledNode() {
        DisabledNode node = assertInstanceOf(DisabledNode.class, new BodyNode("x").disabled());
        assertTrue(node.isDisabled());
        assertInstanceOf(BodyNode.class, node.child());
        assertEquals(false, assertInstanceOf(DisabledNode.class,
            new BodyNode("x").disabled(false)).isDisabled());
    }

    @Test
    void imageFitDefaultsToCover() {
        assertEquals(ImageFit.COVER, new ImageNode("http://x/y.png").fit());
        assertEquals(ImageFit.CONTAIN, new ImageNode("http://x/y.png", ImageFit.CONTAIN).fit());
        assertEquals(ImageFit.COVER, new ImageNode("http://x/y.png", null).fit());
    }

    @Test
    void headerSecondaryConstructorHasNoLeadingOrActions() {
        HeaderNode header = new HeaderNode("Titulo");
        assertEquals(null, header.leading());
        assertTrue(header.actions().isEmpty());
    }

    @Test
    void nestedStylesComposeViaMerge() {
        // Dos StyledNode anidados (estilo local sobre estilo de contenedor):
        Component inner = new BodyNode("x").style(Style.empty().font(18));
        Component outer = new ColumnNode(List.of(inner)).style(Style.empty().pad(8));
        StyledNode outerStyled = assertInstanceOf(StyledNode.class, outer);
        assertEquals(8.0, outerStyled.style().padding().left());
    }
}
