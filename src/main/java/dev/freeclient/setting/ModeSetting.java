package dev.freeclient.setting;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> options;

    public ModeSetting(String id, String name, String initialValue, List<String> options) {
        this(id, name, initialValue, new ValidatedOptions(options));
    }

    private ModeSetting(String id, String name, String initialValue, ValidatedOptions validated) {
        super(id, name, initialValue, value -> normalizeMode(value, validated.values()));
        this.options = validated.values();
    }

    public List<String> options() {
        return options;
    }

    private static String normalizeMode(String value, List<String> options) {
        if (!options.contains(value)) {
            throw new IllegalArgumentException("Value is not an available mode: " + value);
        }
        return value;
    }

    private static final class ValidatedOptions {
        private final List<String> values;

        private ValidatedOptions(List<String> source) {
            this.values = validate(source);
        }

        private List<String> values() {
            return values;
        }

        private static List<String> validate(List<String> source) {
            if (source == null) {
                throw new IllegalArgumentException("Mode options cannot be null");
            }

            List<String> options = List.copyOf(source);
            if (options.isEmpty()) {
                throw new IllegalArgumentException("Mode options cannot be empty");
            }
            if (options.stream().anyMatch(String::isBlank)) {
                throw new IllegalArgumentException("Mode options must be non-blank");
            }
            if (options.stream().distinct().count() != options.size()) {
                throw new IllegalArgumentException("Mode options must be unique");
            }
            return options;
        }
    }
}
