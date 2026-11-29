package analyzer.classify;

import analyzer.record.Record;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ClassifierChain {

    private final List<RecordClassifier> classifiers;

    public ClassifierChain(List<RecordClassifier> classifiers) {
        this.classifiers = List.copyOf(classifiers);
    }

    public Optional<Record> classify(Map<String, String> fields) {
        for (RecordClassifier classifier : classifiers) {
            Optional<Record> record = classifier.classify(fields);
            if (record.isPresent()) {
                return record;
            }
        }
        return Optional.empty();
    }
}
