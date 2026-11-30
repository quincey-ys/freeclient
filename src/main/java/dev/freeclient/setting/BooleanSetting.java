package dev.freeclient.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String id, String name, boolean initialValue) {
        super(id, name, initialValue, value -> value);
    }
}
