package analyzer.classify;

import analyzer.record.AccessRecord;
import analyzer.record.Record;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class AccessClassifier implements RecordClassifier {

    private static final Set<String> RESULTS = Set.of("GRANTED", "DENIED");

    @Override
    public Optional<Record> classify(Map<String, String> fields) {
        String user = fields.get("user");
        String door = fields.get("door");
        String result = fields.get("result");
        String duration = fields.get("duration_ms");
        if (user == null || door == null || duration == null || result == null || !RESULTS.contains(result)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AccessRecord(user, door, result, Integer.parseInt(duration)));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
