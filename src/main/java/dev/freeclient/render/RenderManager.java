package dev.freeclient.render;

import dev.freeclient.FreeClient;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.Set;

/**
 * Owns FreeClient's HUD layer registrations.
 *
 * <p>Elements are attached before chat so they render above the main HUD and
 * below chat. The element itself is responsible for extracting its render
 * data through Minecraft's GUI graphics API.</p>
 */
public final class RenderManager {
    private final Set<Identifier> registeredHudElements = new HashSet<>();

    /**
     * Registers a HUD element immediately before the vanilla chat layer.
     *
     * @param path mod-local identifier path, for example "coordinates"
     * @param element element implementation
     */
    public void registerHudElement(String path, HudElement element) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("HUD element path cannot be blank");
        }
        if (element == null) {
            throw new IllegalArgumentException("HUD element cannot be null");
        }

        Identifier id = Identifier.fromNamespaceAndPath(FreeClient.MOD_ID, path);
        if (!registeredHudElements.add(id)) {
            throw new IllegalArgumentException("Duplicate HUD element id: " + id);
        }

        try {
            HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id, element);
        } catch (RuntimeException registrationFailure) {
            registeredHudElements.remove(id);
            throw registrationFailure;
        }
    }

    /**
     * Removes a previously registered HUD element.
     *
     * @param path mod-local identifier path used during registration
     * @return true when an element was registered and removed
     */
    public boolean unregisterHudElement(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }

        Identifier id = Identifier.fromNamespaceAndPath(FreeClient.MOD_ID, path);
        if (!registeredHudElements.remove(id)) {
            return false;
        }

        HudElementRegistry.removeElement(id);
        return true;
    }
}
