package analyzer.output;

import java.io.IOException;
import java.util.Map;

public interface OutputWriter {
    void write(String name, Map<String, Object> data) throws IOException;
}
