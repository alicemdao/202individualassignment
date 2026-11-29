package analyzer.classify;

import analyzer.record.Record;
import java.util.Map;
import java.util.Optional;

public interface RecordClassifier {
    Optional<Record> classify(Map<String, String> fields);
}
