package analyzer.classify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import analyzer.record.AccessRecord;
import analyzer.record.DeviceEvent;
import analyzer.record.SensorReading;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ClassifierTest {

    private final ClassifierChain chain = new ClassifierChain(List.of(
            new SensorClassifier(), new DeviceEventClassifier(), new AccessClassifier()));

    @Test
    void classifiesSensorReading() {
        assertEquals(new SensorReading("temp", 21.5),
                chain.classify(Map.of("sensor", "temp", "device", "t1", "reading", "21.5")).orElseThrow());
    }

    @Test
    void rejectsNonNumericReading() {
        SensorClassifier classifier = new SensorClassifier();
        assertTrue(classifier.classify(Map.of("sensor", "temp", "reading", "abc")).isEmpty());
        assertTrue(classifier.classify(Map.of("sensor", "temp", "reading", "5d")).isEmpty());
        assertTrue(classifier.classify(Map.of("sensor", "temp", "reading", "NaN")).isEmpty());
    }

    @Test
    void rejectsSensorWithoutReading() {
        assertTrue(new SensorClassifier().classify(Map.of("sensor", "temp")).isEmpty());
    }

    @Test
    void classifiesDeviceEvent() {
        assertEquals(new DeviceEvent("lock-7", "ERROR"),
                chain.classify(Map.of("severity", "ERROR", "device", "lock-7", "msg", "x")).orElseThrow());
    }

    @Test
    void rejectsUnknownSeverity() {
        assertTrue(new DeviceEventClassifier().classify(Map.of("severity", "DEBUG", "device", "d")).isEmpty());
    }

    @Test
    void classifiesAccessRecord() {
        assertEquals(new AccessRecord("user-42", "door-A", "DENIED", 30),
                chain.classify(Map.of("user", "user-42", "door", "door-A", "result", "DENIED", "duration_ms", "30"))
                        .orElseThrow());
    }

    @Test
    void rejectsInvalidAccessResultOrDuration() {
        AccessClassifier classifier = new AccessClassifier();
        assertTrue(classifier.classify(Map.of("user", "u", "door", "d", "result", "MAYBE", "duration_ms", "5")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", "u", "door", "d", "result", "GRANTED", "duration_ms", "5.5")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", "u", "door", "d", "result", "GRANTED")).isEmpty());
    }

    @Test
    void chainSkipsUnrecognizedLine() {
        assertTrue(chain.classify(Map.of("ts", "2024-05-10T08:00:50Z")).isEmpty());
        assertTrue(chain.classify(Map.of("sensor", "temp", "device", "t1", "reading", "abc")).isEmpty());
        assertTrue(chain.classify(Map.of("user", "u", "door", "d", "duration_ms", "5")).isEmpty());
    }
}
