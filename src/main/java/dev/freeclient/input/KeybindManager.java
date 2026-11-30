package dev.freeclient.input;

import dev.freeclient.module.ClientModule;
import dev.freeclient.module.ModuleRegistry;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Edge-triggered GLFW key polling. A held key toggles a module only once. */
public final class KeybindManager {
    private final KeyPressTracker tracker = new KeyPressTracker();

    public boolean tick(Minecraft client, ModuleRegistry modules) {
        boolean changed = false;
        long window = client.getWindow().getWindow();
        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        boolean screenOpen = client.screen != null;

        for (ClientModule module : modules.all()) {
            int keyCode = module.keyCode();
            boolean physicallyDown = keyCode >= 0
                    && focused
                    && GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;

            // Always record physical state, even while a screen is open.
            // Closing a screen while a key is held must not create a new edge.
            if (tracker.update(module.id(), physicallyDown, focused && !screenOpen)) {
                module.toggle();
                changed = true;
            }
        }
        return changed;
    }
}
