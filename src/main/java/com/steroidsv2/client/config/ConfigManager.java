
package com.steroidsv2.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleManager;
import com.steroidsv2.client.setting.Setting;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final ModuleManager modules;
    private File configFile;

    private int guiKeyCode = 54;

    public ConfigManager(ModuleManager modules) {
        this.modules = modules;
    }

    public void setDirectory(File directory) {
        File folder = new File(directory, "steroidsv2");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException("Cannot create config directory: " + folder);
        }
        configFile = new File(folder, "config.json");
    }

    public int getGuiKeyCode() {
        return guiKeyCode;
    }

    public void setGuiKeyCode(int keyCode) {
        guiKeyCode = Math.max(0, keyCode);
    }

    public void save() {
        if (configFile == null) return;

        JsonObject root = new JsonObject();
        root.addProperty("guiKeyCode", guiKeyCode);

        JsonObject moduleRoot = new JsonObject();

        for (ClientModule module : modules.getModules()) {
            JsonObject data = new JsonObject();
            data.addProperty("enabled", module.isEnabled());
            data.addProperty("keyCode", module.getKeyCode());

            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settings.add(setting.getName(), setting.serialize());
            }

            data.add("settings", settings);
            moduleRoot.add(
                    module.getName() + "@" + module.getSource().name(),
                    data
            );
        }

        root.add("modules", moduleRoot);

        File temporaryFile = null;
        try {
            temporaryFile = File.createTempFile("config-", ".tmp", configFile.getParentFile());
            try (FileWriter writer = new FileWriter(temporaryFile)) {
                gson.toJson(root, writer);
            }
            try {
                Files.move(temporaryFile.toPath(), configFile.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile.toPath(), configFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            temporaryFile = null;
        } catch (Exception e) {
            System.err.println("[SteroidsV2] Could not save config: " + e.getMessage());
        } finally {
            if (temporaryFile != null && temporaryFile.exists()) {
                temporaryFile.delete();
            }
        }
    }

    public void saveProfile(String name) {
        if (configFile == null) return;
        File profile = getProfileFile(name);
        if (profile == null) return;
        save();
        try {
            Files.copy(configFile.toPath(), profile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[SteroidsV2] Could not save profile: " + e.getMessage());
        }
    }

    public void loadProfile(String name) {
        if (configFile == null) return;
        File profile = getProfileFile(name);
        if (profile == null || !profile.isFile()) return;
        File previous = configFile;
        configFile = profile;
        load();
        configFile = previous;
    }

    private File getProfileFile(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]{1,24}")) return null;
        File folder = new File(configFile.getParentFile(), "profiles");
        if (!folder.exists() && !folder.mkdirs()) return null;
        return new File(folder, name + ".json");
    }

    public void load() {
        if (configFile == null || !configFile.isFile()) return;

        FileReader reader = null;

        try {
            reader = new FileReader(configFile);
            JsonObject root = gson.fromJson(reader, JsonObject.class);

            if (root == null) return;

            if (root.has("guiKeyCode")) {
                guiKeyCode = Math.max(0, root.get("guiKeyCode").getAsInt());
            }

            if (!root.has("modules") || !root.get("modules").isJsonObject()) {
                return;
            }

            JsonObject moduleRoot = root.getAsJsonObject("modules");

            for (ClientModule module : modules.getModules()) {
                String id = module.getName() + "@" + module.getSource().name();

                if (!moduleRoot.has(id)) continue;

                JsonObject data = moduleRoot.getAsJsonObject(id);

                if (data.has("keyCode")) {
                    module.setKeyCode(data.get("keyCode").getAsInt());
                }

                if (data.has("settings") && data.get("settings").isJsonObject()) {
                    JsonObject settings = data.getAsJsonObject("settings");

                    for (Setting<?> setting : module.getSettings()) {
                        JsonElement value = settings.get(setting.getName());
                        if (value != null) {
                            setting.deserialize(value);
                        }
                    }
                }

                if (data.has("enabled")) {
                    module.setEnabled(data.get("enabled").getAsBoolean());
                }
            }

        } catch (Exception e) {
            System.err.println("[SteroidsV2] Could not load config: " + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignored) { }
            }
        }
    }
}
