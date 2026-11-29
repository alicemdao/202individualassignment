package analyzer.classify;

import analyzer.record.AccessRecord;
import analyzer.record.Record;
import java.util.Map;
import java.util.Optional;

public class AccessClassifier implements RecordClassifier {

    @Override
    public Optional<Record> classify(Map<String, String> fields) {
        String user = fields.get("user");
        String door = fields.get("door");
        String result = fields.get("result");
        String duration = fields.get("duration_ms");
        boolean validResult = "GRANTED".equals(result) || "DENIED".equals(result);
        if (user == null || door == null || duration == null || !validResult) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AccessRecord(user, door, result, Integer.parseInt(duration)));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
