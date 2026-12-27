package cz.dejvax.citydecoration;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardTextTest {
    @Test void acceptsCzechAndUnicodeWithinLimit() {
        assertEquals("Náměstí Míru", BoardText.validate("Náměstí Míru"));
        assertEquals("🚋".repeat(48), BoardText.validate("🚋".repeat(48)));
        assertEquals("", BoardText.validate(""));
    }
    @Test void rejectsLongOrFormattedContent() {
        assertThrows(IllegalArgumentException.class, () -> BoardText.validate("a".repeat(49)));
        for (String value : new String[]{"a\nb", "a\tb", "§4Stop", "a\u202Eb", "a\u0000b"})
            assertThrows(IllegalArgumentException.class, () -> BoardText.validate(value));
    }
    @Test void everyDefaultHasFourValidLines() {
        for (var entry : FurnitureGeometry.OBJECTS.entrySet()) if (entry.getValue().board()) {
            var lines = BoardText.defaults(entry.getKey());
            assertEquals(4, lines.size());
            lines.forEach(BoardText::validate);
        }
    }
}
