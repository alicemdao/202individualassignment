package analyzer.output;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonOutputWriterTest {

    @TempDir
    Path dir;

    @Test
    void writesEmptyObjectWhenNoData() throws Exception {
        new JsonOutputWriter(dir.resolve("out")).write("sensors", Map.of());
        assertEquals("{}\n", Files.readString(dir.resolve("out/sensors.json")));
    }

    @Test
    void writesPrettyPrintedJsonWithTwoSpaceIndent() throws Exception {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("count", 2);
        data.put("users", List.of("a"));
        new JsonOutputWriter(dir).write("test", data);
        assertEquals("{\n  \"count\": 2,\n  \"users\": [\n    \"a\"\n  ]\n}\n", Files.readString(dir.resolve("test.json")));
    }

    @Test
    void writesEmptyListWithoutSpace() throws Exception {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("flagged_users", List.of());
        new JsonOutputWriter(dir).write("test", data);
        assertEquals("{\n  \"flagged_users\": []\n}\n", Files.readString(dir.resolve("test.json")));
    }
}
