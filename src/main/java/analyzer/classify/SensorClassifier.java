package analyzer.classify;

import analyzer.record.Record;
import analyzer.record.SensorReading;
import java.util.Map;
import java.util.Optional;

public class SensorClassifier implements RecordClassifier {

    @Override
    public Optional<Record> classify(Map<String, String> fields) {
        String sensor = fields.get("sensor");
        String reading = fields.get("reading");
        if (sensor == null || reading == null) {
            return Optional.empty();
        }
        try {
            double value = Double.parseDouble(reading);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return Optional.empty();
            }
            return Optional.of(new SensorReading(sensor, value));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
