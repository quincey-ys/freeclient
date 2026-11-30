package dev.freeclient.event;

import net.minecraft.client.Minecraft;

import java.util.Objects;

/**
 * Published once at the end of each client tick.
 */
public record ClientTickEvent(Minecraft client) {
    public ClientTickEvent {
        Objects.requireNonNull(client, "client");
    }
}
