package dev.freeclient.module;

import net.minecraft.client.Minecraft;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModuleRegistryTest {
    @Test
    void failingModuleIsDisabledWithoutStoppingOtherModules() {
        ModuleRegistry registry = new ModuleRegistry();
        TestModule broken = new TestModule("broken", true);
        TestModule healthy = new TestModule("healthy", false);
        registry.register(broken);
        registry.register(healthy);

        broken.setEnabled(true);
        healthy.setEnabled(true);
        registry.tick(null);

        assertFalse(broken.isEnabled());
        assertTrue(broken.disabled);
        assertEquals(1, broken.ticks);
        assertTrue(healthy.isEnabled());
        assertEquals(1, healthy.ticks);
    }

    @Test
    void moduleStaysDisabledWhenDisableCallbackThrows() {
        ModuleRegistry registry = new ModuleRegistry();
        DisableFailureModule module = new DisableFailureModule();
        registry.register(module);
        module.setEnabled(true);

        registry.tick(null);
        assertFalse(module.isEnabled());

        registry.tick(null);
        assertEquals(1, module.ticks);
    }

    @Test
    void defaultsRegisterAutoSprintDisabled() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.registerDefaults();

        ClientModule autoSprint = registry.get("auto_sprint");
        assertNotNull(autoSprint);
        assertEquals(ModuleCategory.PLAYER, autoSprint.category());
        assertFalse(autoSprint.isEnabled());
    }

    @Test
    void registrationRejectsDuplicateIds() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule("same", false));

        assertThrows(IllegalArgumentException.class,
                () -> registry.register(new TestModule("same", false)));
    }

    private static final class DisableFailureModule extends ClientModule {
        private int ticks;

        private DisableFailureModule() {
            super("disable-failure", "Disable failure", ModuleCategory.UTILITY);
        }

        @Override
        protected void onTick(Minecraft client) {
            ticks++;
            throw new IllegalStateException("tick failure");
        }

        @Override
        protected void onDisable() {
            throw new IllegalStateException("cleanup failure");
        }
    }

    private static final class TestModule extends ClientModule {
        private final boolean failOnTick;
        private int ticks;
        private boolean disabled;

        private TestModule(String id, boolean failOnTick) {
            super(id, id, ModuleCategory.UTILITY);
            this.failOnTick = failOnTick;
        }

        @Override
        protected void onTick(Minecraft client) {
            ticks++;
            if (failOnTick) throw new IllegalStateException("test failure");
        }

        @Override
        protected void onDisable() {
            disabled = true;
        }
    }
}
