package dev.freeclient.setting;

public final class NumberSetting extends Setting<Double> {
    private final double minimum;
    private final double maximum;
    private final double step;

    public NumberSetting(String id, String name, double initialValue,
                         double minimum, double maximum, double step) {
        super(id, name, initialValue, value -> normalizeNumber(value, minimum, maximum, step));
        if (!Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum > maximum) {
            throw new IllegalArgumentException("Invalid numeric range");
        }
        if (!Double.isFinite(step) || step < 0.0) {
            throw new IllegalArgumentException("Step must be finite and non-negative");
        }
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
    }

    public double minimum() { return minimum; }
    public double maximum() { return maximum; }
    public double step() { return step; }

    private static Double normalizeNumber(Double value, double min, double max, double step) {
        if (value == null || !Double.isFinite(value)) throw new IllegalArgumentException("Value must be finite");
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) throw new IllegalArgumentException("Invalid numeric range");
        if (!Double.isFinite(step) || step < 0.0) throw new IllegalArgumentException("Invalid step");
        double clamped = Math.max(min, Math.min(max, value));
        if (step == 0.0) return clamped;
        double snapped = min + Math.round((clamped - min) / step) * step;
        return Math.max(min, Math.min(max, snapped));
    }
}
