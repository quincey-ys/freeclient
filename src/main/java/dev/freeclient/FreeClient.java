package dev.freeclient;

import dev.freeclient.module.ModuleRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry point. All game-facing initialization stays on the client side. */
public final class FreeClient implements ClientModInitializer {
    public static final String MOD_ID = "freeclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static ModuleRegistry modules;

    @Override
    public void onInitializeClient() {
        modules = new ModuleRegistry();
        modules.registerDefaults();
        ClientTickEvents.END_CLIENT_TICK.register(modules::tick);
        LOGGER.info("FreeClient initialized for Minecraft 1.21.11");
    }

    public static ModuleRegistry modules() {
        if (modules == null) throw new IllegalStateException("FreeClient has not been initialized yet");
        return modules;
    }
}
