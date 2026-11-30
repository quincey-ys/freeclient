package dev.freeclient.module;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import dev.freeclient.setting.Setting;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Base lifecycle for opt-in client-side features. */
public abstract class ClientModule {
    private final String id;
    private final String name;
    private final ModuleCategory category;
    private boolean enabled;
    private int keyCode = -1;
    private final Map<String, Setting<?>> settings = new LinkedHashMap<>();

    protected ClientModule(String id, String name, ModuleCategory category) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Module id cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Module name cannot be blank");
        this.id = id;
        this.name = name;
        this.category = Objects.requireNonNull(category, "category");
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final ModuleCategory category() { return category; }
    public final boolean isEnabled() { return enabled; }
    public final int keyCode() { return keyCode; }
    public final void setKeyCode(int keyCode) {
        if (keyCode < -1 || keyCode > GLFW.GLFW_KEY_LAST) throw new IllegalArgumentException("Key code out of range");
        this.keyCode = keyCode;
    }

    public final void addSetting(Setting<?> setting) {
        if (setting == null) throw new IllegalArgumentException("Setting cannot be null");
        if (settings.putIfAbsent(setting.id(), setting) != null) {
            throw new IllegalArgumentException("Duplicate setting id in module " + id + ": " + setting.id());
        }
    }

    public final Setting<?> setting(String id) { return settings.get(id); }
    public final Collection<Setting<?>> settings() {
        return Collections.unmodifiableCollection(settings.values());
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        if (enabled) {
            onEnable();
            this.enabled = true;
        } else {
            onDisable();
            this.enabled = false;
        }
    }

    public final void toggle() { setEnabled(!enabled); }
    public final void tick(Minecraft client) { if (enabled) onTick(client); }

    protected void onEnable() { }
    protected void onDisable() { }
    protected void onTick(Minecraft client) { }
}
