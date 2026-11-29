package analyzer.output;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class JsonOutputWriter implements OutputWriter {

    private final Path outDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public JsonOutputWriter(Path outDir) {
        this.outDir = outDir;
    }

    @Override
    public void write(String name, Map<String, Object> data) throws IOException {
        Files.createDirectories(outDir);
        Files.writeString(outDir.resolve(name + ".json"), gson.toJson(data) + "\n");
    }
}
