package analyzer.parse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class KeyValueLineParserTest {

    private final KeyValueLineParser parser = new KeyValueLineParser();

    @Test
    void parsesSimpleKeyValuePairs() {
        Map<String, String> fields = parser.parse("ts=2024-05-10T08:00:00Z sensor=temp reading=21.5");
        assertEquals(Map.of("ts", "2024-05-10T08:00:00Z", "sensor", "temp", "reading", "21.5"), fields);
    }

    @Test
    void parsesQuotedValueWithSpaces() {
        Map<String, String> fields = parser.parse("severity=ERROR msg=\"Latch jammed now\" code=E41");
        assertEquals("Latch jammed now", fields.get("msg"));
        assertEquals("E41", fields.get("code"));
    }

    @Test
    void corruptedLineGivesEmptyMap() {
        assertTrue(parser.parse("ts=1 ###CORRUPTED LINE### !!!").isEmpty());
    }

    @Test
    void unclosedQuoteGivesEmptyMap() {
        assertTrue(parser.parse("ts=1 msg=\"broken sensor=temp reading=5").isEmpty());
    }

    @Test
    void emptyValueGivesEmptyMap() {
        assertTrue(parser.parse("ts=1 sensor= reading=5").isEmpty());
    }

    @Test
    void quotedValueCanContainEqualsSign() {
        Map<String, String> fields = parser.parse("device=d1 msg=\"a=b c\" severity=INFO");
        assertEquals(Map.of("device", "d1", "msg", "a=b c", "severity", "INFO"), fields);
    }

    @Test
    void emptyLineGivesEmptyMap() {
        assertTrue(parser.parse("   ").isEmpty());
    }
}
