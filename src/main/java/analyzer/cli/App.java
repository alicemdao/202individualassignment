package analyzer.cli;

import analyzer.aggregate.AccessAggregator;
import analyzer.aggregate.Aggregator;
import analyzer.aggregate.DeviceAggregator;
import analyzer.aggregate.SensorAggregator;
import analyzer.classify.AccessClassifier;
import analyzer.classify.ClassifierChain;
import analyzer.classify.DeviceEventClassifier;
import analyzer.classify.SensorClassifier;
import analyzer.output.JsonOutputWriter;
import analyzer.output.OutputWriter;
import analyzer.parse.KeyValueLineParser;
import analyzer.parse.LineParser;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class App {

    private static final String USAGE = "Usage: java -jar analyzer.jar --file <filename.txt> [--outdir <directory>]";

    public static void main(String[] args) {
        System.exit(run(args, System.err));
    }

    public static int run(String[] args, PrintStream err) {
        String file = null;
        String outDir = ".";
        for (int i = 0; i < args.length; i += 2) {
            String option = args[i];
            if (!option.equals("--file") && !option.equals("--outdir")) {
                err.println("Error: unknown option " + option + ". " + USAGE);
                return 1;
            }
            if (i + 1 >= args.length) {
                err.println("Error: missing value for " + option + ". " + USAGE);
                return 1;
            }
            if (option.equals("--file")) {
                file = args[i + 1];
            } else {
                outDir = args[i + 1];
            }
        }
        if (file == null) {
            err.println("Error: --file is required. " + USAGE);
            return 1;
        }
        Path input = Path.of(file);
        if (!Files.isRegularFile(input)) {
            err.println("Error: input file not found: " + file);
            return 1;
        }

        LineParser parser = new KeyValueLineParser();
        ClassifierChain chain = new ClassifierChain(List.of(
                new SensorClassifier(),
                new DeviceEventClassifier(),
                new AccessClassifier()));
        Map<String, Aggregator> aggregators = Map.of(
                "sensors", new SensorAggregator(),
                "devices", new DeviceAggregator(),
                "access", new AccessAggregator());
        OutputWriter writer = new JsonOutputWriter(Path.of(outDir));

        try {
            String text = new String(Files.readAllBytes(input), StandardCharsets.UTF_8);
            for (String line : text.split("\\R")) {
                chain.classify(parser.parse(line))
                        .ifPresent(record -> aggregators.values().forEach(a -> a.add(record)));
            }
            for (Map.Entry<String, Aggregator> entry : aggregators.entrySet()) {
                writer.write(entry.getKey(), entry.getValue().result());
            }
        } catch (IOException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
        return 0;
    }
}
