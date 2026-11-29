package analyzer.aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import analyzer.record.DeviceEvent;
import analyzer.record.SensorReading;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SensorAggregatorTest {

    @Test
    void computesStatisticsPerSensor() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.add(new SensorReading("humidity_percent", 40));
        aggregator.add(new SensorReading("humidity_percent", 50));
        aggregator.add(new SensorReading("temp", 21.5));

        Map<?, ?> humidity = (Map<?, ?>) aggregator.result().get("humidity_percent");
        assertEquals(2, humidity.get("count"));
        assertEquals(40L, humidity.get("minimum"));
        assertEquals(45L, humidity.get("median"));
        assertEquals(45L, humidity.get("average"));
        assertEquals(50L, humidity.get("maximum"));
        assertEquals(5L, humidity.get("std_dev"));

        Map<?, ?> temp = (Map<?, ?>) aggregator.result().get("temp");
        assertEquals(1, temp.get("count"));
        assertEquals(21.5, temp.get("median"));
    }

    @Test
    void ignoresOtherRecordTypesAndIsEmptyByDefault() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.add(new DeviceEvent("d", "INFO"));
        assertTrue(aggregator.result().isEmpty());
    }

    @Test
    void medianOfOddAndEvenLists() {
        assertEquals(2.0, SensorAggregator.median(List.of(3.0, 1.0, 2.0)));
        assertEquals(2.5, SensorAggregator.median(List.of(4.0, 1.0, 3.0, 2.0)));
    }

    @Test
    void populationStandardDeviation() {
        assertEquals(5.0, SensorAggregator.stdDev(List.of(40.0, 50.0)), 1e-9);
    }

    @Test
    void roundsToOneDecimalAndDropsTrailingZero() {
        assertEquals(40L, SensorAggregator.round1(40.0));
        assertEquals(21.3, SensorAggregator.round1(21.25));
        assertEquals(2.7, SensorAggregator.round1(2.6925));
    }
}
