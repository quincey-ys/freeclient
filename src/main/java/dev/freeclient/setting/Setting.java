package dev.freeclient.setting;

import java.util.Objects;
import java.util.function.UnaryOperator;

/** A typed setting with a stable identifier and a normalized value. */
public abstract class Setting<T> {
    private final String id;
    private final String name;
    private final UnaryOperator<T> normalizer;
    private T value;

    protected Setting(String id, String name, T initialValue, UnaryOperator<T> normalizer) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Setting id cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Setting name cannot be blank");
        this.id = id;
        this.name = name;
        this.normalizer = Objects.requireNonNull(normalizer, "normalizer");
        this.value = normalize(initialValue);
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final T get() { return value; }

    public final void set(T next) {
        value = normalize(next);
    }

    private T normalize(T candidate) {
        return Objects.requireNonNull(normalizer.apply(candidate), "Normalized setting value");
    }
}
