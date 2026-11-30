package dev.freeclient.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.freeclient.FreeClient;
import dev.freeclient.module.ClientModule;
import dev.freeclient.module.ModuleRegistry;
import dev.freeclient.setting.BooleanSetting;
import dev.freeclient.setting.ModeSetting;
import dev.freeclient.setting.NumberSetting;
import dev.freeclient.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Reads and writes module state using an atomic JSON replacement. */
public final class ConfigManager {
    private final Path configFile;

    public ConfigManager() {
        this(FabricLoader.getInstance().getConfigDir().resolve("freeclient.json"));
    }

    ConfigManager(Path configFile) {
        this.configFile = configFile;
    }

    public void load(ModuleRegistry registry) {
        if (!Files.isRegularFile(configFile)) return;

        try {
            JsonElement rootElement = JsonParser.parseString(
                    Files.readString(configFile, StandardCharsets.UTF_8)
            );
            if (!rootElement.isJsonObject()) {
                throw new IllegalStateException("Config root must be a JSON object");
            }

            JsonObject root = rootElement.getAsJsonObject();
            if (root.has("schemaVersion") && root.get("schemaVersion").getAsInt() != 1) {
                FreeClient.LOGGER.warn("Unsupported FreeClient config schema in {}", configFile);
                return;
            }

            JsonObject savedModules = root.has("modules") && root.get("modules").isJsonObject()
                    ? root.getAsJsonObject("modules") : new JsonObject();

            for (ClientModule module : registry.all()) {
                try {
                    if (!savedModules.has(module.id())
                            || !savedModules.get(module.id()).isJsonObject()) {
                        continue;
                    }

                    JsonObject saved = savedModules.getAsJsonObject(module.id());
                    if (saved.has("keyCode") && saved.get("keyCode").isJsonPrimitive()
                            && saved.get("keyCode").getAsJsonPrimitive().isNumber()) {
                        try {
                            module.setKeyCode(saved.get("keyCode").getAsInt());
                        } catch (RuntimeException exception) {
                            FreeClient.LOGGER.warn(
                                    "Ignoring invalid keybind for module {}", module.id(), exception
                            );
                        }
                    }

                    if (saved.has("settings") && saved.get("settings").isJsonObject()) {
                        JsonObject settings = saved.getAsJsonObject("settings");
                        for (Setting<?> setting : module.settings()) {
                            if (!settings.has(setting.id())) continue;
                            try {
                                apply(setting, settings.get(setting.id()));
                            } catch (RuntimeException exception) {
                                FreeClient.LOGGER.warn(
                                        "Ignoring invalid value for setting {}.{}",
                                        module.id(), setting.id(), exception
                                );
                            }
                        }
                    }

                    if (saved.has("enabled") && saved.get("enabled").isJsonPrimitive()
                            && saved.get("enabled").getAsJsonPrimitive().isBoolean()) {
                        module.setEnabled(saved.get("enabled").getAsBoolean());
                    }
                } catch (RuntimeException moduleFailure) {
                    FreeClient.LOGGER.warn(
                            "Could not fully restore saved state for module {}", module.id(), moduleFailure
                    );
                }
            }
        } catch (IOException | RuntimeException exception) {
            FreeClient.LOGGER.error("Could not load config from {}", configFile, exception);
        }
    }

    public void save(ModuleRegistry registry) {
        JsonObject root = new JsonObject();
        root.addProperty("schemaVersion", 1);
        JsonObject modules = new JsonObject();

        for (ClientModule module : registry.all()) {
            JsonObject saved = new JsonObject();
            saved.addProperty("enabled", module.isEnabled());
            saved.addProperty("keyCode", module.keyCode());

            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.settings()) {
                settings.add(setting.id(), encode(setting));
            }

            saved.add("settings", settings);
            modules.add(module.id(), saved);
        }
        root.add("modules", modules);

        Path parent = configFile.toAbsolutePath().getParent();
        Path temporary = configFile.resolveSibling(configFile.getFileName() + ".tmp");
        try {
            if (parent != null) Files.createDirectories(parent);
            Files.writeString(temporary, root.toString(), StandardCharsets.UTF_8);

            try {
                Files.move(
                        temporary, configFile,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, configFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            FreeClient.LOGGER.error("Could not save config to {}", configFile, exception);
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupException) {
                FreeClient.LOGGER.warn(
                        "Could not remove temporary config file {}", temporary, cleanupException
                );
            }
        }
    }

    private static JsonElement encode(Setting<?> setting) {
        if (setting instanceof BooleanSetting value) {
            return new com.google.gson.JsonPrimitive(value.get());
        }
        if (setting instanceof NumberSetting value) {
            return new com.google.gson.JsonPrimitive(value.get());
        }
        if (setting instanceof ModeSetting value) {
            return new com.google.gson.JsonPrimitive(value.get());
        }
        throw new IllegalArgumentException("Unsupported setting type: " + setting.getClass().getName());
    }

    private static void apply(Setting<?> setting, JsonElement value) {
        if (value == null || !value.isJsonPrimitive()) {
            throw new IllegalArgumentException("Expected primitive setting value");
        }

        if (setting instanceof BooleanSetting booleanSetting) {
            if (!value.getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException("Expected boolean");
            }
            booleanSetting.set(value.getAsBoolean());
        } else if (setting instanceof NumberSetting numberSetting) {
            if (!value.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("Expected number");
            }
            numberSetting.set(value.getAsDouble());
        } else if (setting instanceof ModeSetting modeSetting) {
            if (!value.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Expected string");
            }
            modeSetting.set(value.getAsString());
        }
    }
}
