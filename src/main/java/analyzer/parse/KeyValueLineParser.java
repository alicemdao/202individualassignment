package analyzer.parse;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KeyValueLineParser implements LineParser {

    private static final Pattern PAIR = Pattern.compile("([^\\s=]+)=(?:\"([^\"]*)\"|(\\S*))");

    @Override
    public Map<String, String> parse(String line) {
        Map<String, String> fields = new HashMap<>();
        Matcher m = PAIR.matcher(line);
        while (m.find()) {
            String value = m.group(2) != null ? m.group(2) : m.group(3);
            fields.put(m.group(1), value);
        }
        return fields;
    }
}
