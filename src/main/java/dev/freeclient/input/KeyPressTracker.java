package dev.freeclient.input;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks physical key state and identifies one press edge per held interval.
 *
 * <p>Input state is recorded even when toggling is temporarily disallowed,
 * such as while a screen is open. This prevents a held key from triggering
 * when that screen closes.</p>
 */
final class KeyPressTracker {
    private final Map<String, Boolean> wasDown = new HashMap<>();

    boolean update(String id, boolean physicallyDown, boolean mayToggle) {
        boolean previouslyDown = wasDown.getOrDefault(id, false);
        wasDown.put(id, physicallyDown);
        return physicallyDown && !previouslyDown && mayToggle;
    }

    void forget(String id) {
        wasDown.remove(id);
    }
}
