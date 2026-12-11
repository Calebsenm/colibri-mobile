package colibriui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ColorTest {

    @Test
    void parsesHex6() {
        Color c = Color.hex("#3F51B5");
        assertEquals(0x3F, c.r());
        assertEquals(0x51, c.g());
        assertEquals(0xB5, c.b());
        assertEquals(255, c.a());
    }

    @Test
    void parsesHex8WithAlpha() {
        Color c = Color.hex("#804CAF50");
        assertEquals(128, c.a());
        assertEquals(0x4C, c.r());
    }

    @Test
    void toArgbIsAndroidLayout() {
        assertEquals(0xFF3F51B5, Color.hex("#3F51B5").toArgb());
    }

    @Test
    void invalidHexThrows() {
        assertThrows(IllegalArgumentException.class, () -> Color.hex("#XYZ"));
        assertThrows(IllegalArgumentException.class, () -> Color.hex("#12345"));
    }

    @Test
    void channelOutOfRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> Color.rgb(256, 0, 0));
    }

    @Test
    void hexRoundTrip() {
        assertEquals("#4CAF50", Color.hex("#4CAF50").toHexString());
    }
}
