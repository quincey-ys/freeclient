package dev.freeclient.setting;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> options;

    public ModeSetting(String id, String name, String initialValue, List<String> options) {
        this(id, name, initialValue, immutableOptions(options), true);
    }

    private ModeSetting(String id, String name, String initialValue, List<String> options, boolean validated) {
        super(id, name, initialValue, value -> normalizeMode(value, options));
        this.options = options;
        if (this.options.isEmpty()) throw new IllegalArgumentException("Mode options cannot be empty");
        if (this.options.stream().anyMatch(option -> option.isBlank())) {
            throw new IllegalArgumentException("Mode options must be non-blank");
        }
        if (this.options.stream().distinct().count() != this.options.size()) {
            throw new IllegalArgumentException("Mode options must be unique");
        }
    }

    public List<String> options() { return options; }

    private static List<String> immutableOptions(List<String> options) {
        if (options == null) throw new IllegalArgumentException("Mode options cannot be null");
        return List.copyOf(options);
    }

    private static String normalizeMode(String value, List<String> options) {
        if (options == null || !options.contains(value)) {
            throw new IllegalArgumentException("Value is not an available mode: " + value);
        }
        return value;
    }
}
