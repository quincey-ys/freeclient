package dev.freeclient.setting;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> options;

    public ModeSetting(String id, String name, String initialValue, List<String> options) {
        super(id, name, initialValue, value -> normalizeMode(value, options));
        if (options == null || options.isEmpty()) throw new IllegalArgumentException("Mode options cannot be empty");
        this.options = List.copyOf(options);
        if (this.options.stream().anyMatch(option -> option == null || option.isBlank())) {
            throw new IllegalArgumentException("Mode options must be non-blank");
        }
        if (this.options.stream().distinct().count() != this.options.size()) {
            throw new IllegalArgumentException("Mode options must be unique");
        }
    }

    public List<String> options() { return options; }

    private static String normalizeMode(String value, List<String> options) {
        if (options == null || !options.contains(value)) {
            throw new IllegalArgumentException("Value is not an available mode: " + value);
        }
        return value;
    }
}
