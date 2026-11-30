package dev.freeclient.input;

import dev.freeclient.module.ClientModule;
import dev.freeclient.module.ModuleRegistry;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/** Edge-triggered GLFW key polling. A held key toggles a module only once. */
public final class KeybindManager {
    private final Map<String, Boolean> wasDown = new HashMap<>();

    public boolean tick(Minecraft client, ModuleRegistry modules) {
        boolean changed = false;
        long window = client.getWindow().getWindow();
        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        boolean screenOpen = client.screen != null;

        for (ClientModule module : modules.all()) {
            int keyCode = module.keyCode();
            if (keyCode < 0) {
                wasDown.put(module.id(), false);
                continue;
            }

            boolean physicallyDown = focused
                    && GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;
            boolean previouslyDown = wasDown.getOrDefault(module.id(), false);

            // Track physical state even with a screen open, so closing a screen
            // while a key is held cannot create a synthetic key-press edge.
            if (physicallyDown && !previouslyDown && !screenOpen) {
                module.toggle();
                changed = true;
            }
            wasDown.put(module.id(), physicallyDown);
        }
        return changed;
    }
}
