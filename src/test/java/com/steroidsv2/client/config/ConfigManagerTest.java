package com.steroidsv2.client.config;

import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleCategory;
import com.steroidsv2.client.module.ModuleManager;
import com.steroidsv2.client.module.ModuleSource;
import com.steroidsv2.client.setting.NumberSetting;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConfigManagerTest {
    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void saveAndLoadRestoresModuleStateAndSettings() throws Exception {
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(temporaryFolder.newFolder());

        module.value.setValue(7.0D);
        module.setKeyCode(42);
        module.setEnabled(true);
        config.save();

        module.value.setValue(8.0D);
        module.setKeyCode(43);
        module.setEnabled(false);
        config.save();

        module.value.setValue(2.0D);
        module.setKeyCode(0);
        module.setEnabled(true);
        config.load();

        assertEquals(Double.valueOf(8.0D), module.value.getValue());
        assertEquals(43, module.getKeyCode());
        assertFalse(module.isEnabled());
    }

    private static final class TestModule extends ClientModule {
        private final NumberSetting value =
                addSetting(new NumberSetting("Value", 1.0D, 0.0D, 10.0D, 1.0D));

        private TestModule() {
            super("Config test", "Temporary config test module",
                    ModuleCategory.MISC, ModuleSource.CUSTOM);
        }
    }
}
