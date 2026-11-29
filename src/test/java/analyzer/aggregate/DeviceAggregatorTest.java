package analyzer.aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import analyzer.record.DeviceEvent;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DeviceAggregatorTest {

    @Test
    void countsBySeverityAndDevice() {
        DeviceAggregator aggregator = new DeviceAggregator();
        aggregator.add(new DeviceEvent("thermostat-01", "INFO"));
        aggregator.add(new DeviceEvent("thermostat-01", "INFO"));
        aggregator.add(new DeviceEvent("thermostat-01", "WARN"));
        aggregator.add(new DeviceEvent("lock-07", "ERROR"));

        Map<?, ?> result = aggregator.result();
        assertEquals(Map.of("CRITICAL", 0, "ERROR", 1, "WARN", 1, "INFO", 2), result.get("by_severity"));
        Map<?, ?> thermostat = (Map<?, ?>) ((Map<?, ?>) result.get("by_device")).get("thermostat-01");
        assertEquals(3, thermostat.get("total"));
        assertEquals("INFO", thermostat.get("most_frequent_severity"));
    }

    @Test
    void tieBreaksToHighestSeverity() {
        DeviceAggregator aggregator = new DeviceAggregator();
        aggregator.add(new DeviceEvent("lock-07", "INFO"));
        aggregator.add(new DeviceEvent("lock-07", "CRITICAL"));
        aggregator.add(new DeviceEvent("lock-07", "WARN"));

        Map<?, ?> lock = (Map<?, ?>) ((Map<?, ?>) aggregator.result().get("by_device")).get("lock-07");
        assertEquals("CRITICAL", lock.get("most_frequent_severity"));
    }

    @Test
    void emptyWhenNoEvents() {
        assertTrue(new DeviceAggregator().result().isEmpty());
    }
}
