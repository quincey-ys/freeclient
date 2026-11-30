package dev.freeclient;

import dev.freeclient.config.ConfigManager;
import dev.freeclient.event.ClientScheduler;
import dev.freeclient.event.ClientTickEvent;
import dev.freeclient.event.EventBus;
import dev.freeclient.input.KeybindManager;
import dev.freeclient.module.ModuleRegistry;
import dev.freeclient.render.RenderManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FreeClient implements ClientModInitializer {
    public static final String MOD_ID = "freeclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ModuleRegistry modules;
    private static ConfigManager config;
    private static KeybindManager keybinds;
    private static RenderManager renderManager;
    private static EventBus eventBus;
    private static ClientScheduler scheduler;

    @Override
    public void onInitializeClient() {
        modules = new ModuleRegistry();
        modules.registerDefaults();

        config = new ConfigManager();
        config.load(modules);
        keybinds = new KeybindManager();
        renderManager = new RenderManager();
        eventBus = new EventBus();
        scheduler = new ClientScheduler();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            eventBus.post(new ClientTickEvent(client));
            scheduler.tick();
            modules.tick(client);
            if (keybinds.tick(client, modules)) config.save(modules);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save(modules));

        LOGGER.info("FreeClient initialized for Minecraft 1.21.11");
    }

    public static ModuleRegistry modules() {
        if (modules == null) throw new IllegalStateException("FreeClient has not been initialized yet");
        return modules;
    }

    public static ConfigManager config() {
        if (config == null) throw new IllegalStateException("FreeClient has not been initialized yet");
        return config;
    }

    public static RenderManager renderManager() {
        if (renderManager == null) throw new IllegalStateException("FreeClient has not been initialized yet");
        return renderManager;
    }

    public static EventBus eventBus() {
        if (eventBus == null) throw new IllegalStateException("FreeClient has not been initialized yet");
        return eventBus;
    }

    public static ClientScheduler scheduler() {
        if (scheduler == null) throw new IllegalStateException("FreeClient has not been initialized yet");
        return scheduler;
    }
}
