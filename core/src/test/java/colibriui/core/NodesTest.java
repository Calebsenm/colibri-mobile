package colibriui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import colibriui.core.nodes.ClickableNode;
import colibriui.core.nodes.StyledNode;
import colibriui.core.nodes.containers.GridNode;
import colibriui.core.nodes.layout.ColumnNode;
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
    void nestedStylesComposeViaMerge() {
        // Dos StyledNode anidados (estilo local sobre estilo de contenedor):
        Component inner = new BodyNode("x").style(Style.empty().font(18));
        Component outer = new ColumnNode(List.of(inner)).style(Style.empty().pad(8));
        StyledNode outerStyled = assertInstanceOf(StyledNode.class, outer);
        assertEquals(8.0, outerStyled.style().padding().left());
    }
}
