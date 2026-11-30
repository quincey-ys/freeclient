package dev.freeclient.module;

import net.minecraft.client.Minecraft;

/** Base lifecycle for opt-in client-side features. */
public abstract class ClientModule {
    private final String id;
    private final String name;
    private final ModuleCategory category;
    private boolean enabled;

    protected ClientModule(String id, String name, ModuleCategory category) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Module id cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Module name cannot be blank");
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final ModuleCategory category() { return category; }
    public final boolean isEnabled() { return enabled; }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public final void toggle() { setEnabled(!enabled); }
    public final void tick(Minecraft client) { if (enabled) onTick(client); }

    protected void onEnable() { }
    protected void onDisable() { }
    protected void onTick(Minecraft client) { }
}
