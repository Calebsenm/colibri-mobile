package colibriui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StyleTest {

    @Test
    void emptyHasAllNullFields() {
        Style s = Style.empty();
        assertNull(s.fontSize());
        assertNull(s.isBold());
        assertNull(s.color());
        assertNull(s.padding());
        assertNull(s.background());
    }

    @Test
    void fluentBuildersAreImmutable() {
        Style base = Style.empty();
        Style derived = base.font(20).bold().pad(8);
        // La instancia original no cambia (record inmutable).
        assertNull(base.fontSize());
        assertNull(base.isBold());
        assertEquals(20.0, derived.fontSize());
        assertTrue(derived.isBold());
        assertEquals(8.0, derived.padding().left());
    }

    @Test
    void mergeOtherWinsWhenNonNull() {
        Style base = Style.empty().font(16).fg(Color.hex("#FF0000")).pad(4);
        Style over = Style.empty().font(28).bold();
        Style merged = base.merge(over);
        assertEquals(28.0, merged.fontSize());
        assertTrue(merged.isBold());
        // Lo que 'over' no define se conserva de base.
        assertEquals(Color.hex("#FF0000"), merged.color());
        assertEquals(4.0, merged.padding().left());
    }

    @Test
    void mergeNullReturnsSameInstance() {
        Style s = Style.empty().font(12);
        assertTrue(s.merge(null) == s);
    }

    @Test
    void symmetricPaddingMapsHorizontalAndVertical() {
        Style s = Style.empty().pad(10, 20);
        assertEquals(10.0, s.padding().left());
        assertEquals(20.0, s.padding().top());
        assertEquals(10.0, s.padding().right());
        assertEquals(20.0, s.padding().bottom());
    }
}
