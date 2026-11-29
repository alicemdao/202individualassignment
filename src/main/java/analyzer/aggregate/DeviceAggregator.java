package analyzer.aggregate;

import analyzer.record.DeviceEvent;
import analyzer.record.Record;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DeviceAggregator implements Aggregator {

    private static final List<String> SEVERITY_ORDER = List.of("CRITICAL", "ERROR", "WARN", "INFO");

    private final Map<String, Integer> bySeverity = new HashMap<>();
    private final Map<String, Map<String, Integer>> byDevice = new TreeMap<>();

    @Override
    public void add(Record record) {
        if (record instanceof DeviceEvent e) {
            bySeverity.merge(e.severity(), 1, Integer::sum);
            byDevice.computeIfAbsent(e.device(), k -> new HashMap<>()).merge(e.severity(), 1, Integer::sum);
        }
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        if (byDevice.isEmpty()) {
            return result;
        }
        Map<String, Object> severities = new LinkedHashMap<>();
        for (String severity : SEVERITY_ORDER) {
            severities.put(severity, bySeverity.getOrDefault(severity, 0));
        }
        Map<String, Object> devices = new LinkedHashMap<>();
        byDevice.forEach((device, counts) -> {
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("total", counts.values().stream().mapToInt(Integer::intValue).sum());
            summary.put("most_frequent_severity", mostFrequent(counts));
            devices.put(device, summary);
        });
        result.put("by_severity", severities);
        result.put("by_device", devices);
        return result;
    }

    private static String mostFrequent(Map<String, Integer> counts) {
        String best = null;
        int bestCount = 0;
        for (String severity : SEVERITY_ORDER) {
            int count = counts.getOrDefault(severity, 0);
            if (count > bestCount) {
                best = severity;
                bestCount = count;
            }
        }
        return best;
    }
}
