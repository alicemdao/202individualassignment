package analyzer.record;

public record DeviceEvent(String device, String severity) implements Record {
}
