package analyzer.aggregate;

import analyzer.record.AccessRecord;
import analyzer.record.Record;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AccessAggregator implements Aggregator {

    private static final int FLAG_THRESHOLD = 3;

    private final Map<String, List<AccessRecord>> byDoor = new TreeMap<>();

    @Override
    public void add(Record record) {
        if (record instanceof AccessRecord a) {
            byDoor.computeIfAbsent(a.door(), k -> new ArrayList<>()).add(a);
        }
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        byDoor.forEach((door, records) -> result.put(door, summarize(records)));
        return result;
    }

    private static Map<String, Object> summarize(List<AccessRecord> records) {
        List<Integer> durations = new ArrayList<>();
        int granted = 0;
        int denied = 0;
        Map<String, Integer> deniedByUser = new TreeMap<>();
        for (AccessRecord r : records) {
            durations.add(r.durationMs());
            if ("GRANTED".equals(r.result())) {
                granted++;
            } else {
                denied++;
                deniedByUser.merge(r.user(), 1, Integer::sum);
            }
        }
        Collections.sort(durations);

        Map<String, Object> times = new LinkedHashMap<>();
        times.put("min", durations.get(0));
        times.put("50_percentile", percentile(durations, 50));
        times.put("90_percentile", percentile(durations, 90));
        times.put("99_percentile", percentile(durations, 99));
        times.put("max", durations.get(durations.size() - 1));

        Map<String, Object> results = new LinkedHashMap<>();
        results.put("GRANTED", granted);
        results.put("DENIED", denied);

        List<String> flagged = new ArrayList<>();
        deniedByUser.forEach((user, count) -> {
            if (count >= FLAG_THRESHOLD) {
                flagged.add(user);
            }
        });

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("decision_times", times);
        summary.put("results", results);
        summary.put("flagged_users", flagged);
        return summary;
    }

    static int percentile(List<Integer> sortedValues, int p) {
        int index = (int) Math.ceil(p * sortedValues.size() / 100.0) - 1;
        return sortedValues.get(index);
    }
}
