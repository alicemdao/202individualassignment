package analyzer.aggregate;

import analyzer.record.Record;
import analyzer.record.SensorReading;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SensorAggregator implements Aggregator {

    private final Map<String, List<Double>> readings = new TreeMap<>();

    @Override
    public void add(Record record) {
        if (record instanceof SensorReading r) {
            readings.computeIfAbsent(r.sensor(), k -> new ArrayList<>()).add(r.reading());
        }
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        readings.forEach((sensor, values) -> {
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", values.size());
            stats.put("minimum", round1(Collections.min(values)));
            stats.put("median", round1(median(values)));
            stats.put("average", round1(average(values)));
            stats.put("maximum", round1(Collections.max(values)));
            stats.put("std_dev", round1(stdDev(values)));
            result.put(sensor, stats);
        });
        return result;
    }

    static double median(List<Double> values) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int n = sorted.size();
        if (n % 2 == 1) {
            return sorted.get(n / 2);
        }
        return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    static double average(List<Double> values) {
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.size();
    }

    static double stdDev(List<Double> values) {
        double mean = average(values);
        double sum = 0;
        for (double v : values) {
            sum += (v - mean) * (v - mean);
        }
        return Math.sqrt(sum / values.size());
    }

    static Number round1(double value) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
        if (rounded.stripTrailingZeros().scale() <= 0) {
            return rounded.longValue();
        }
        return rounded.doubleValue();
    }
}
