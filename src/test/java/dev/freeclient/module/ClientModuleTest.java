package dev.freeclient.module;

import dev.freeclient.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class ClientModuleTest {
    @Test
    void enableAndDisableCallbacksRunExactlyOncePerTransition() {
        LifecycleModule module = new LifecycleModule();
        module.setEnabled(true);
        module.setEnabled(true);
        module.setEnabled(false);
        module.setEnabled(false);

        assertEquals(1, module.enables);
        assertEquals(1, module.disables);
        assertFalse(module.isEnabled());
    }

    @Test
    void failedEnableDoesNotMarkModuleEnabled() {
        LifecycleModule module = new LifecycleModule();
        module.failEnable = true;

        assertThrows(IllegalStateException.class, () -> module.setEnabled(true));
        assertFalse(module.isEnabled());
        assertEquals(1, module.enables);
    }

    @Test
    void failedDisableStillLeavesModuleDisabled() {
        LifecycleModule module = new LifecycleModule();
        module.setEnabled(true);
        module.failDisable = true;

        assertThrows(IllegalStateException.class, () -> module.setEnabled(false));
        assertFalse(module.isEnabled());
        assertEquals(1, module.disables);
    }

    @Test
    void tickOnlyRunsWhileEnabled() {
        LifecycleModule module = new LifecycleModule();
        module.tick(null);
        module.setEnabled(true);
        module.tick(null);
        module.setEnabled(false);
        module.tick(null);

        assertEquals(1, module.ticks);
    }

    @Test
    void keyCodeAcceptsUnboundAndValidKeysButRejectsOutOfRangeValues() {
        LifecycleModule module = new LifecycleModule();

        module.setKeyCode(-1);
        assertEquals(-1, module.keyCode());
        module.setKeyCode(65);
        assertEquals(65, module.keyCode());

        assertThrows(IllegalArgumentException.class, () -> module.setKeyCode(-2));
        assertThrows(IllegalArgumentException.class, () -> module.setKeyCode(0xFFFF));
    }

    @Test
    void settingIdsAreUniqueAndSettingsViewIsReadOnly() {
        LifecycleModule module = new LifecycleModule();
        BooleanSetting enabled = new BooleanSetting("enabled", "Enabled", true);
        module.addSetting(enabled);

        assertSame(enabled, module.setting("enabled"));
        assertThrows(IllegalArgumentException.class,
                () -> module.addSetting(new BooleanSetting("enabled", "Duplicate", false)));

        Collection<?> view = module.settings();
        assertEquals(1, view.size());
        assertThrows(UnsupportedOperationException.class, view::clear);
    }

    @Test
    void constructorRejectsInvalidMetadata() {
        assertThrows(IllegalArgumentException.class,
                () -> new InvalidMetadataModule(null, "Name"));
        assertThrows(IllegalArgumentException.class,
                () -> new InvalidMetadataModule("id", " "));
        assertThrows(NullPointerException.class,
                () -> new NullCategoryModule());
    }

    private static final class LifecycleModule extends ClientModule {
        private int enables;
        private int disables;
        private int ticks;
        private boolean failEnable;
        private boolean failDisable;

        private LifecycleModule() {
            super("lifecycle", "Lifecycle", ModuleCategory.UTILITY);
        }

        @Override
        protected void onEnable() {
            enables++;
            if (failEnable) throw new IllegalStateException("enable failure");
        }

        @Override
        protected void onDisable() {
            disables++;
            if (failDisable) throw new IllegalStateException("disable failure");
        }

        @Override
        protected void onTick(Minecraft client) {
            ticks++;
        }
    }

    private static final class InvalidMetadataModule extends ClientModule {
        private InvalidMetadataModule(String id, String name) {
            super(id, name, ModuleCategory.UTILITY);
        }
    }

    private static final class NullCategoryModule extends ClientModule {
        private NullCategoryModule() {
            super("null-category", "Null category", null);
        }
    }
}
