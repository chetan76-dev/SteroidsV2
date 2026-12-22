package com.steroidsv2.client.module;

import com.steroidsv2.client.config.ConfigManager;
import com.steroidsv2.client.module.*;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.Setting;
import java.io.File;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;

public class DisplayModuleConfigTest {
    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void pingAndCorrectionHudDefaultsDoNotOverlapCoordinates() {
        assertEquals(52.0, numberSetting(new PingModule(ModuleSource.A), "Y position").getDefaultValue(), 0.0);
        assertEquals(72.0, numberSetting(new FlagDetectorModule(ModuleSource.A), "Y position").getDefaultValue(), 0.0);
    }

    @Test
    public void displaySettingsRoundTripForEveryPriorityModule() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager sourceManager = createManager();
        ConfigManager sourceConfig = new ConfigManager(sourceManager);
        sourceConfig.setDirectory(root);
        for (ClientModule module : sourceManager.getModules()) {
            for (Setting<?> setting : module.getSettings()) setNonDefaultValue(setting);
            module.setKeyCode(31 + sourceManager.getModules().indexOf(module));
        }
        sourceConfig.setGuiKeyCode(42);
        assertEquals(true, sourceConfig.save());

        ModuleManager restoredManager = createManager();
        ConfigManager restoredConfig = new ConfigManager(restoredManager);
        restoredConfig.setDirectory(root);
        restoredConfig.load();
        assertEquals(42, restoredConfig.getGuiKeyCode());

        for (ClientModule source : sourceManager.getModules()) {
            ClientModule restored = restoredManager.find(source.getName(), source.getSource());
            assertEquals(source.getKeyCode(), restored.getKeyCode());
            assertEquals(source.getSettings().size(), restored.getSettings().size());
            for (int i = 0; i < source.getSettings().size(); i++) {
                assertEquals(source.getSettings().get(i).serialize().toString(),
                        restored.getSettings().get(i).serialize().toString());
            }
        }
    }

    private static ModuleManager createManager() {
        ModuleManager manager = new ModuleManager();
        manager.register(new CoordinatesModule(ModuleSource.A));
        manager.register(new CrosshairModule(ModuleSource.A));
        manager.register(new KeystrokesModule(ModuleSource.A));
        manager.register(new NotificationsModule(ModuleSource.A));
        manager.register(new PingModule(ModuleSource.A));
        return manager;
    }

    private static NumberSetting numberSetting(ClientModule module, String name) {
        for (Setting<?> setting : module.getSettings()) {
            if (name.equals(setting.getName())) return (NumberSetting) setting;
        }
        throw new AssertionError("Missing setting " + name);
    }

    private static void setNonDefaultValue(Setting<?> setting) {
        if (setting instanceof BooleanSetting) {
            BooleanSetting value = (BooleanSetting) setting;
            value.setValue(!value.getDefaultValue());
        } else if (setting instanceof NumberSetting) {
            NumberSetting value = (NumberSetting) setting;
            double replacement = value.getMinimum();
            if (Double.compare(replacement, value.getDefaultValue()) == 0) {
                replacement = value.getMaximum();
            }
            value.setValue(replacement);
        } else if (setting instanceof ModeSetting) {
            ModeSetting value = (ModeSetting) setting;
            value.setValue(value.getModes().get(value.getModes().size() - 1));
        }
    }
}
