package dev.freeclient.module.modules;

import dev.freeclient.module.ClientModule;
import dev.freeclient.module.ModuleCategory;
import net.minecraft.client.Minecraft;

/**
 * Automatically sprints while moving forward in an integrated single-player world.
 */
public final class AutoSprintModule extends ClientModule {
    public AutoSprintModule() {
        super("auto_sprint", "Auto Sprint", ModuleCategory.PLAYER);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (!client.hasSingleplayerServer() || client.player == null || client.level == null) {
            return;
        }

        if (client.screen != null
                || !client.options.keyUp.isDown()
                || client.options.keyShift.isDown()
                || client.player.isUsingItem()
                || client.player.isPassenger()) {
            return;
        }

        client.player.setSprinting(true);
    }
}
