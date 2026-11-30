package dev.freeclient.input;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KeyPressTrackerTest {
    @Test
    void reportsOnlyTheFirstFrameOfAKeyPress() {
        KeyPressTracker tracker = new KeyPressTracker();

        assertTrue(tracker.update("module", true, true));
        assertFalse(tracker.update("module", true, true));
        assertFalse(tracker.update("module", true, true));
        assertFalse(tracker.update("module", false, true));
        assertTrue(tracker.update("module", true, true));
    }

    @Test
    void recordsPressesWhileTogglingIsDisallowed() {
        KeyPressTracker tracker = new KeyPressTracker();

        assertFalse(tracker.update("module", true, false));
        assertFalse(tracker.update("module", true, true));
        assertFalse(tracker.update("module", false, true));
        assertTrue(tracker.update("module", true, true));
    }

    @Test
    void tracksModulesIndependently() {
        KeyPressTracker tracker = new KeyPressTracker();

        assertTrue(tracker.update("first", true, true));
        assertTrue(tracker.update("second", true, true));
        assertFalse(tracker.update("first", true, true));
        assertFalse(tracker.update("second", true, true));
    }

    @Test
    void forgettingModuleStateAllowsFreshPressEdge() {
        KeyPressTracker tracker = new KeyPressTracker();

        assertTrue(tracker.update("module", true, true));
        tracker.forget("module");
        assertTrue(tracker.update("module", true, true));
    }

    @Test
    void unboundKeyStateCanBeResetByRecordingKeyUp() {
        KeyPressTracker tracker = new KeyPressTracker();

        assertTrue(tracker.update("module", true, true));
        assertFalse(tracker.update("module", false, false));
        assertTrue(tracker.update("module", true, true));
    }
}
