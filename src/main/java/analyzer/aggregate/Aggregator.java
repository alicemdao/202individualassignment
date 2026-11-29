package analyzer.aggregate;

import analyzer.record.Record;
import java.util.Map;

public interface Aggregator {
    void add(Record record);

    Map<String, Object> result();
}
