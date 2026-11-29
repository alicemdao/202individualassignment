package analyzer.classify;

import analyzer.record.DeviceEvent;
import analyzer.record.Record;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class DeviceEventClassifier implements RecordClassifier {

    private static final Set<String> SEVERITIES = Set.of("CRITICAL", "ERROR", "WARN", "INFO");

    @Override
    public Optional<Record> classify(Map<String, String> fields) {
        String severity = fields.get("severity");
        String device = fields.get("device");
        if (device == null || severity == null || !SEVERITIES.contains(severity)) {
            return Optional.empty();
        }
        return Optional.of(new DeviceEvent(device, severity));
    }
}
