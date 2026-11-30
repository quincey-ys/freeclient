package dev.freeclient.module;

import net.minecraft.client.Minecraft;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

public final class ModuleRegistry {
    private final Map<String, ClientModule> modules = new LinkedHashMap<>();

    public void register(ClientModule module) {
        if (module == null) throw new IllegalArgumentException("Module cannot be null");
        if (modules.putIfAbsent(module.id(), module) != null) {
            throw new IllegalArgumentException("Duplicate module id: " + module.id());
        }
    }

    public ClientModule get(String id) { return modules.get(id); }
    public Collection<ClientModule> all() { return Collections.unmodifiableCollection(modules.values()); }

    public List<ClientModule> byCategory(ModuleCategory category) {
        return modules.values().stream()
                .filter(module -> module.category() == category)
                .toList();
    }

    public void tick(Minecraft client) {
        for (ClientModule module : modules.values()) module.tick(client);
    }

    /** No default modules are enabled until their behavior is explicitly specified. */
    public void registerDefaults() { }
}
