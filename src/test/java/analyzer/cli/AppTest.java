package analyzer.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppTest {

    @TempDir
    Path dir;

    private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
    private final PrintStream err = new PrintStream(errBytes);

    @Test
    void missingFileArgumentFails() {
        assertEquals(1, App.run(new String[] {}, err));
        assertTrue(errBytes.toString().contains("--file is required"));
    }

    @Test
    void optionWithoutValueFails() throws Exception {
        Path input = Files.writeString(dir.resolve("events.txt"), "ts=1");
        assertEquals(1, App.run(new String[] {"--file", input.toString(), "--outdir"}, err));
        assertTrue(errBytes.toString().contains("missing value for --outdir"));
    }

    @Test
    void unknownOptionFails() throws Exception {
        Path input = Files.writeString(dir.resolve("events.txt"), "ts=1");
        assertEquals(1, App.run(new String[] {"--file", input.toString(), "--bogus", "x"}, err));
        assertTrue(errBytes.toString().contains("unknown option --bogus"));
    }

    @Test
    void nonexistentFileFails() {
        assertEquals(1, App.run(new String[] {"--file", dir.resolve("nope.txt").toString()}, err));
        assertTrue(errBytes.toString().contains("not found"));
    }

    @Test
    void endToEndOnSampleFile() throws Exception {
        Path input = dir.resolve("events.txt");
        Files.writeString(input, String.join("\n",
                "ts=1 sensor=humidity_percent device=h reading=45",
                "ts=2 severity=INFO device=t1 msg=\"Heartbeat OK\"",
                "ts=3 ###CORRUPTED LINE### !!!",
                "ts=4 sensor=temp reading=abc"));
        Path out = dir.resolve("results");

        assertEquals(0, App.run(new String[] {"--file", input.toString(), "--outdir", out.toString()}, err));
        assertTrue(Files.readString(out.resolve("sensors.json")).contains("\"humidity_percent\""));
        assertTrue(Files.readString(out.resolve("devices.json")).contains("\"most_frequent_severity\": \"INFO\""));
        assertEquals("{}\n", Files.readString(out.resolve("access.json")));
    }
}
