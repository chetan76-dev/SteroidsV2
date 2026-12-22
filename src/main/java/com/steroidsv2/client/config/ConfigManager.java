package com.steroidsv2.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleManager;
import com.steroidsv2.client.setting.Setting;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ConfigManager {
    private static final String DEFAULT_PROFILE = "default";
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final ModuleManager modules;
    private File configFile;
    private String activeProfile = DEFAULT_PROFILE;
    private int guiKeyCode = 54;

    public ConfigManager(ModuleManager modules) {
        this.modules = modules;
    }

    public void setDirectory(File directory) {
        if (directory == null) throw new IllegalArgumentException("Config directory cannot be null");
        File folder = new File(directory, "steroidsv2");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException("Cannot create config directory: " + folder);
        }
        configFile = new File(folder, "config.json");
    }

    public int getGuiKeyCode() { return guiKeyCode; }
    public void setGuiKeyCode(int keyCode) { guiKeyCode = keyCode; }
    public String getActiveProfile() { return activeProfile; }

    public List<String> getProfiles() {
        List<String> result = new ArrayList<String>();
        result.add(DEFAULT_PROFILE);
        File folder = getProfilesDirectory(false);
        File[] files = folder == null ? null : folder.listFiles();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                if (file.isFile() && name.endsWith(".json")) {
                    String profile = name.substring(0, name.length() - 5);
                    if (isValidProfileName(profile) && !DEFAULT_PROFILE.equals(profile)) result.add(profile);
                }
            }
        }
        Collections.sort(result, new Comparator<String>() {
            @Override public int compare(String left, String right) {
                if (DEFAULT_PROFILE.equals(left)) return -1;
                if (DEFAULT_PROFILE.equals(right)) return 1;
                return left.compareToIgnoreCase(right);
            }
        });
        return Collections.unmodifiableList(result);
    }

    /** Save the current in-memory configuration as a named profile and make it active. */
    public boolean saveProfile(String name) {
        if (DEFAULT_PROFILE.equals(name)) {
            if (configFile == null) return false;
            activeProfile = DEFAULT_PROFILE;
            return writeAtomically(configFile, serializeCurrent());
        }
        File profile = getProfileFile(name, true);
        if (profile == null) return false;
        String previous = activeProfile;
        activeProfile = name;
        if (!writeAtomically(profile, serializeCurrent())) {
            activeProfile = previous;
            return false;
        }
        if (configFile != null) return updateActiveProfile(name);
        return true;
    }

    /** Create a profile from the current configuration. */
    public boolean createProfile(String name) {
        File profile = getProfileFile(name, true);
        if (profile == null || profile.exists()) return false;
        if (DEFAULT_PROFILE.equals(activeProfile) && !save()) return false;
        if (!writeAtomically(profile, serializeCurrent())) return false;
        activeProfile = name;
        return updateActiveProfile(name);
    }

    /** Load a profile and make subsequent autosaves target it. */
    public void loadProfile(String name) {
        if (configFile == null) return;
        File profile = getProfileFile(name, false);
        if (DEFAULT_PROFILE.equals(name)) {
            if (!loadFrom(configFile)) return;
            String previous = activeProfile;
            activeProfile = DEFAULT_PROFILE;
            if (!updateActiveProfile(DEFAULT_PROFILE)) activeProfile = previous;
            return;
        }
        if (profile == null || !profile.isFile() || !loadFrom(profile)) return;
        activeProfile = name;
        updateActiveProfile(name);
    }

    public boolean renameProfile(String oldName, String newName) {
        if (DEFAULT_PROFILE.equals(oldName)) return false;
        File source = getProfileFile(oldName, false);
        File target = getProfileFile(newName, true);
        if (source == null || target == null || !source.isFile() || target.exists()) return false;
        try {
            Files.move(source.toPath(), target.toPath());
            if (oldName.equals(activeProfile)) activeProfile = newName;
            return updateActiveProfile(activeProfile);
        } catch (Exception e) {
            System.err.println("[SteroidsV2] Could not rename profile: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteProfile(String name) {
        if (DEFAULT_PROFILE.equals(name)) return false;
        File profile = getProfileFile(name, false);
        if (profile == null || !profile.isFile()) return false;
        if (!profile.delete()) return false;
        if (name.equals(activeProfile)) {
            activeProfile = DEFAULT_PROFILE;
            loadFrom(configFile);
        }
        return updateActiveProfile(activeProfile);
    }

    /** Autosave the default profile in config.json or the currently selected named profile. */
    public boolean save() {
        if (configFile == null) return false;
        if (DEFAULT_PROFILE.equals(activeProfile)) {
            return writeAtomically(configFile, serializeCurrent());
        }
        File profile = getProfileFile(activeProfile, true);
        return profile != null && writeAtomically(profile, serializeCurrent())
                && updateActiveProfile(activeProfile);
    }

    public void load() {
        if (configFile == null || !configFile.isFile()) return;
        if (!loadFrom(configFile)) return;
        String stored = readActiveProfile(configFile);
        if (stored != null && !DEFAULT_PROFILE.equals(stored)) {
            File profile = getProfileFile(stored, false);
            if (profile != null && profile.isFile() && loadFrom(profile)) activeProfile = stored;
            else activeProfile = DEFAULT_PROFILE;
        } else {
            activeProfile = DEFAULT_PROFILE;
        }
    }

    private JsonObject serializeCurrent() {
        JsonObject root = new JsonObject();
        root.addProperty("guiKeyCode", guiKeyCode);
        root.addProperty("activeProfile", activeProfile);
        JsonObject moduleRoot = new JsonObject();
        for (ClientModule module : modules.getModules()) {
            JsonObject data = new JsonObject();
            data.addProperty("enabled", module.isEnabled());
            data.addProperty("keyCode", module.getKeyCode());
            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) settings.add(setting.getName(), setting.serialize());
            data.add("settings", settings);
            moduleRoot.add(module.getModuleId(), data);
        }
        root.add("modules", moduleRoot);
        return root;
    }

    private boolean loadFrom(File file) {
        JsonObject root;
        try (FileReader reader = new FileReader(file)) {
            root = gson.fromJson(reader, JsonObject.class);
        } catch (Exception e) {
            System.err.println("[SteroidsV2] Could not load config " + file.getName() + ": " + e.getMessage());
            return false;
        }
        if (root == null || root.isJsonNull()) return false;
        JsonElement moduleElement = root.get("modules");
        JsonObject moduleRoot = moduleElement != null && moduleElement.isJsonObject()
                ? moduleElement.getAsJsonObject() : null;

        try {
            if (root.has("guiKeyCode") && root.get("guiKeyCode").isJsonPrimitive()) {
                guiKeyCode = root.get("guiKeyCode").getAsInt();
            }
        } catch (RuntimeException ignored) { }

        if (moduleRoot == null) return true;
        for (ClientModule module : modules.getModules()) {
            JsonElement moduleElementForId = moduleRoot.get(module.getModuleId());
            if (moduleElementForId == null || !moduleElementForId.isJsonObject()) continue;
            JsonObject data = moduleElementForId.getAsJsonObject();
            try {
                JsonElement key = data.get("keyCode");
                if (key != null && key.isJsonPrimitive()) module.setKeyCode(key.getAsInt());
            } catch (RuntimeException ignored) { }
            JsonElement settingsElement = data.get("settings");
            if (settingsElement != null && settingsElement.isJsonObject()) {
                JsonObject settings = settingsElement.getAsJsonObject();
                for (Setting<?> setting : module.getSettings()) {
                    JsonElement value = settings.get(setting.getName());
                    if (value == null) continue;
                    try {
                        JsonElement previousValue = setting.serialize();
                        setting.deserialize(value);
                        if (!previousValue.equals(setting.serialize())) {
                            module.onSettingChanged(setting);
                        }
                    } catch (RuntimeException invalidSetting) {
                        System.err.println("[SteroidsV2] Ignoring invalid setting " + module.getModuleId()
                                + "." + setting.getName());
                    }
                }
            }
            try {
                JsonElement enabled = data.get("enabled");
                if (enabled != null && enabled.isJsonPrimitive()) module.setEnabled(enabled.getAsBoolean());
            } catch (RuntimeException ignored) { }
        }
        return true;
    }

    private boolean updateActiveProfile(String profile) {
        if (configFile == null) return false;
        JsonObject root = null;
        if (configFile.isFile()) {
            try (FileReader reader = new FileReader(configFile)) {
                root = gson.fromJson(reader, JsonObject.class);
            } catch (Exception ignored) { }
        }
        if (configFile.isFile() && (root == null || root.isJsonNull())) return false;
        if (root == null) root = serializeCurrent();
        root.addProperty("activeProfile", profile);
        return writeAtomically(configFile, root);
    }

    private String readActiveProfile(File file) {
        try (FileReader reader = new FileReader(file)) {
            JsonObject root = gson.fromJson(reader, JsonObject.class);
            if (root == null || !root.has("activeProfile")) return null;
            String name = root.get("activeProfile").getAsString();
            return isValidProfileName(name) ? name : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private File getProfilesDirectory(boolean create) {
        if (configFile == null) return null;
        File folder = new File(configFile.getParentFile(), "profiles");
        if (create && !folder.exists() && !folder.mkdirs()) return null;
        return folder;
    }

    private File getProfileFile(String name, boolean createDirectory) {
        if (!isValidProfileName(name) || DEFAULT_PROFILE.equals(name)) return null;
        File folder = getProfilesDirectory(createDirectory);
        return folder == null ? null : new File(folder, name + ".json");
    }

    private static boolean isValidProfileName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]{1,24}");
    }

    private boolean writeAtomically(File destination, JsonObject root) {
        File temporaryFile = null;
        try {
            File parent = destination.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) return false;
            temporaryFile = File.createTempFile("config-", ".tmp", parent);
            try (FileWriter writer = new FileWriter(temporaryFile)) {
                gson.toJson(root, writer);
            }
            try {
                Files.move(temporaryFile.toPath(), destination.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            temporaryFile = null;
            return true;
        } catch (Exception e) {
            System.err.println("[SteroidsV2] Could not save config: " + e.getMessage());
            return false;
        } finally {
            if (temporaryFile != null && temporaryFile.exists()) temporaryFile.delete();
        }
    }
}
