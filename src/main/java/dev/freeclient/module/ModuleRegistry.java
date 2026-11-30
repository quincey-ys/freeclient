package dev.freeclient.module;

import dev.freeclient.FreeClient;
import dev.freeclient.module.modules.AutoSprintModule;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * Ticks a stable snapshot so registration during a callback cannot invalidate
     * iteration. A broken module is isolated and disabled without stopping peers.
     */
    public void tick(Minecraft client) {
        for (ClientModule module : new ArrayList<>(modules.values())) {
            if (!module.isEnabled()) continue;
            try {
                module.tick(client);
            } catch (RuntimeException tickFailure) {
                FreeClient.LOGGER.error("Module {} failed during tick and will be disabled", module.id(), tickFailure);
                try {
                    module.setEnabled(false);
                } catch (RuntimeException disableFailure) {
                    tickFailure.addSuppressed(disableFailure);
                    FreeClient.LOGGER.error("Module {} also failed while disabling", module.id(), disableFailure);
                }
            }
        }
    }

    /** No default modules are enabled until their behavior is explicitly specified. */
    public void registerDefaults() {
        register(new AutoSprintModule());
    }
}
