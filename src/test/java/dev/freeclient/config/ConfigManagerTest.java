package dev.freeclient.config;

import dev.freeclient.module.ClientModule;
import dev.freeclient.module.ModuleCategory;
import dev.freeclient.module.ModuleRegistry;
import dev.freeclient.setting.BooleanSetting;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigManagerTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void savesAndRestoresModuleStateAndSettings() throws Exception {
        Path configPath = temporaryDirectory.resolve("freeclient.json");
        ModuleRegistry sourceRegistry = new ModuleRegistry();
        TestModule source = new TestModule("sample");
        source.addSetting(new BooleanSetting("enabled_option", "Enabled option", false));
        source.setKeyCode(42);
        source.setEnabled(true);
        ((BooleanSetting) source.setting("enabled_option")).set(true);
        sourceRegistry.register(source);

        new ConfigManager(configPath).save(sourceRegistry);

        ModuleRegistry targetRegistry = new ModuleRegistry();
        TestModule target = new TestModule("sample");
        target.addSetting(new BooleanSetting("enabled_option", "Enabled option", false));
        targetRegistry.register(target);
        new ConfigManager(configPath).load(targetRegistry);

        assertTrue(target.isEnabled());
        assertEquals(42, target.keyCode());
        assertTrue(((BooleanSetting) target.setting("enabled_option")).get());
        assertTrue(Files.isRegularFile(configPath));
    }

    @Test
    void unsupportedSchemaDoesNotChangeModuleState() throws Exception {
        Path configPath = temporaryDirectory.resolve("future.json");
        Files.writeString(configPath, """
                {"schemaVersion": 999, "modules": {"sample": {"enabled": true}}}
                """);

        ModuleRegistry registry = new ModuleRegistry();
        TestModule module = new TestModule("sample");
        registry.register(module);

        new ConfigManager(configPath).load(registry);

        assertFalse(module.isEnabled());
    }

    @Test
    void oneModuleRestoreFailureDoesNotBlockOtherModules() throws Exception {
        Path configPath = temporaryDirectory.resolve("partial.json");
        Files.writeString(configPath, """
                {
                  "schemaVersion": 1,
                  "modules": {
                    "broken": {"enabled": true},
                    "healthy": {"enabled": true}
                  }
                }
                """);

        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new TestModule("broken", true));
        TestModule healthy = new TestModule("healthy");
        registry.register(healthy);

        new ConfigManager(configPath).load(registry);

        assertFalse(registry.get("broken").isEnabled());
        assertTrue(healthy.isEnabled());
    }

    private static final class TestModule extends ClientModule {
        private final boolean failOnEnable;

        private TestModule(String id) {
            this(id, false);
        }

        private TestModule(String id, boolean failOnEnable) {
            super(id, id, ModuleCategory.UTILITY);
            this.failOnEnable = failOnEnable;
        }

        @Override
        protected void onEnable() {
            if (failOnEnable) {
                throw new IllegalStateException("expected test failure");
            }
        }
    }
}
