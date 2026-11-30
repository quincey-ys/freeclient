package dev.freeclient.setting;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SettingTest {
    @Test
    void booleanSettingStoresUpdates() {
        BooleanSetting setting = new BooleanSetting("enabled", "Enabled", false);

        assertFalse(setting.get());
        setting.set(true);
        assertTrue(setting.get());
    }

    @Test
    void numberSettingClampsAndSnapsToStep() {
        NumberSetting setting = new NumberSetting("range", "Range", 4.2, 0.0, 10.0, 0.5);

        assertEquals(4.0, setting.get(), 1.0e-9);
        setting.set(14.0);
        assertEquals(10.0, setting.get(), 1.0e-9);
        setting.set(-3.0);
        assertEquals(0.0, setting.get(), 1.0e-9);
    }

    @Test
    void numberSettingRejectsNonFiniteValues() {
        NumberSetting setting = new NumberSetting("range", "Range", 1.0, 0.0, 5.0, 0.0);

        assertThrows(IllegalArgumentException.class, () -> setting.set(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new NumberSetting("bad", "Bad", 1.0, 0.0, 5.0, Double.POSITIVE_INFINITY));
    }

    @Test
    void modeSettingAcceptsOnlyDeclaredOptions() {
        ModeSetting setting = new ModeSetting("mode", "Mode", "First", List.of("First", "Second"));

        setting.set("Second");
        assertEquals("Second", setting.get());
        assertThrows(IllegalArgumentException.class, () -> setting.set("Third"));
    }

    @Test
    void modeSettingCopiesOptionsAndExposesImmutableList() {
        List<String> source = new ArrayList<>(List.of("First", "Second"));
        ModeSetting setting = new ModeSetting("mode", "Mode", "First", source);
        source.add("Third");

        assertEquals(List.of("First", "Second"), setting.options());
        assertThrows(UnsupportedOperationException.class, () -> setting.options().add("Third"));
    }

    @Test
    void modeSettingRejectsDuplicateOptions() {
        assertThrows(IllegalArgumentException.class,
                () -> new ModeSetting("mode", "Mode", "First", List.of("First", "First")));
    }
}
