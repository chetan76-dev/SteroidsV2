package com.steroidsv2.client.module;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.steroidsv2.client.config.ConfigManager;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.Setting;
import com.steroidsv2.client.setting.StringSetting;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.IdentityHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class CatalogueCompatibilityTest {
    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void everyRegisteredIdAndSettingRoundTripsWithExistingConfigKeys() throws Exception {
        ModuleManager modules = new ModuleManager();
        ModuleCatalogue.register(modules);
        ConfigManager config = new ConfigManager(modules);
        File configRoot = temporaryFolder.newFolder();
        config.setDirectory(configRoot);

        Map<ClientModule, Integer> expectedKeys = new IdentityHashMap<ClientModule, Integer>();
        Map<Setting<?>, String> expectedSettings = new IdentityHashMap<Setting<?>, String>();
        int moduleIndex = 0;
        int settingIndex = 0;
        for (ClientModule module : modules.getModules()) {
            int keyCode = 30 + moduleIndex++;
            module.setKeyCode(keyCode);
            expectedKeys.put(module, keyCode);
            for (Setting<?> setting : module.getSettings()) {
                moveToDistinctValue(setting, settingIndex++);
                expectedSettings.put(setting, setting.serialize().toString());
            }
        }

        config.save();
        File file = new File(new File(configRoot, "steroidsv2"), "config.json");
        JsonObject moduleData = new JsonParser().parse(
                new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonObject("modules");
        assertEquals(modules.getModules().size(), moduleData.entrySet().size());

        for (ClientModule module : modules.getModules()) {
            String moduleKey = module.getName() + "@" + module.getSource().name();
            assertTrue("Missing source-qualified config key: " + moduleKey, moduleData.has(moduleKey));
            JsonObject settings = moduleData.getAsJsonObject(moduleKey).getAsJsonObject("settings");
            for (Setting<?> setting : module.getSettings()) {
                assertTrue("Missing setting config key " + moduleKey + "/" + setting.getName(),
                        settings.has(setting.getName()));
                moveToDifferentValueAgain(setting, settingIndex++);
            }
            module.setKeyCode(0);
        }

        config.load();
        for (ClientModule module : modules.getModules()) {
            assertEquals("Key code did not round-trip for " + module.getName() + "@" + module.getSource(),
                    expectedKeys.get(module).intValue(), module.getKeyCode());
            for (Setting<?> setting : module.getSettings()) {
                assertEquals("Setting did not round-trip for " + module.getName() + "@"
                                + module.getSource() + "/" + setting.getName(),
                        expectedSettings.get(setting), setting.serialize().toString());
            }
        }
    }

    private static void moveToDistinctValue(Setting<?> setting, int salt) {
        if (setting instanceof BooleanSetting) {
            BooleanSetting value = (BooleanSetting) setting;
            value.setValue(!value.getValue());
        } else if (setting instanceof NumberSetting) {
            NumberSetting value = (NumberSetting) setting;
            value.setValue(value.getValue().doubleValue() == value.getMinimum()
                    ? value.getMaximum() : value.getMinimum());
        } else if (setting instanceof ModeSetting) {
            ModeSetting value = (ModeSetting) setting;
            for (String mode : value.getModes()) {
                if (!mode.equals(value.getValue())) {
                    value.setValue(mode);
                    break;
                }
            }
        } else if (setting instanceof StringSetting) {
            ((StringSetting) setting).setValue("phase1-baseline-" + salt);
        }
    }

    private static void moveToDifferentValueAgain(Setting<?> setting, int salt) {
        if (setting instanceof BooleanSetting) {
            BooleanSetting value = (BooleanSetting) setting;
            value.setValue(!value.getValue());
        } else if (setting instanceof NumberSetting) {
            NumberSetting value = (NumberSetting) setting;
            value.setValue(value.getValue().doubleValue() == value.getMinimum()
                    ? value.getMaximum() : value.getMinimum());
        } else if (setting instanceof ModeSetting) {
            ModeSetting value = (ModeSetting) setting;
            for (String mode : value.getModes()) {
                if (!mode.equals(value.getValue())) {
                    value.setValue(mode);
                    break;
                }
            }
        } else if (setting instanceof StringSetting) {
            ((StringSetting) setting).setValue("phase1-after-save-" + salt);
        }
    }
}
