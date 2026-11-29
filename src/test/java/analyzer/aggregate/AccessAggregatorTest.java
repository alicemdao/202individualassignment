package analyzer.aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import analyzer.record.AccessRecord;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AccessAggregatorTest {

    @Test
    void computesDecisionTimesResultsAndFlags() {
        AccessAggregator aggregator = new AccessAggregator();
        aggregator.add(new AccessRecord("user-42", "door-A", "DENIED", 30));
        aggregator.add(new AccessRecord("user-42", "door-A", "DENIED", 28));
        aggregator.add(new AccessRecord("user-42", "door-A", "DENIED", 35));
        aggregator.add(new AccessRecord("user-08", "door-A", "GRANTED", 18));

        Map<?, ?> door = (Map<?, ?>) aggregator.result().get("door-A");
        Map<?, ?> times = (Map<?, ?>) door.get("decision_times");
        assertEquals(18, times.get("min"));
        assertEquals(28, times.get("50_percentile"));
        assertEquals(35, times.get("90_percentile"));
        assertEquals(35, times.get("99_percentile"));
        assertEquals(35, times.get("max"));
        assertEquals(Map.of("GRANTED", 1, "DENIED", 3), door.get("results"));
        assertEquals(List.of("user-42"), door.get("flagged_users"));
    }

    @Test
    void doesNotFlagUsersBelowThresholdOrAcrossDoors() {
        AccessAggregator aggregator = new AccessAggregator();
        aggregator.add(new AccessRecord("user-1", "door-A", "DENIED", 10));
        aggregator.add(new AccessRecord("user-1", "door-A", "DENIED", 10));
        aggregator.add(new AccessRecord("user-1", "door-B", "DENIED", 10));

        Map<?, ?> result = aggregator.result();
        assertEquals(List.of(), ((Map<?, ?>) result.get("door-A")).get("flagged_users"));
        assertEquals(List.of(), ((Map<?, ?>) result.get("door-B")).get("flagged_users"));
    }

    @Test
    void emptyWhenNoRecords() {
        assertTrue(new AccessAggregator().result().isEmpty());
    }

    @Test
    void nearestRankPercentile() {
        List<Integer> sorted = List.of(10, 20, 30, 40);
        assertEquals(20, AccessAggregator.percentile(sorted, 50));
        assertEquals(40, AccessAggregator.percentile(sorted, 90));
        assertEquals(40, AccessAggregator.percentile(sorted, 99));
        assertEquals(7, AccessAggregator.percentile(List.of(7), 50));
    }
}
