package com.steroidsv2.client.config;

import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleCategory;
import com.steroidsv2.client.module.ModuleManager;
import com.steroidsv2.client.module.ModuleSource;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.StringSetting;
import org.junit.Rule;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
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


    @Test
    public void negativeMouseCodesRoundTripThroughDefaultProfile() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);

        config.setGuiKeyCode(-100);
        module.setKeyCode(-99);
        assertTrue(config.save());

        config.setGuiKeyCode(54);
        module.setKeyCode(65);
        config.load();

        assertEquals(-100, config.getGuiKeyCode());
        assertEquals(-99, module.getKeyCode());
    }

    @Test
    public void negativeMouseCodesRoundTripThroughNamedProfile() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);

        config.setGuiKeyCode(54);
        module.setKeyCode(65);
        assertTrue(config.save());
        assertTrue(config.createProfile("mouse"));
        config.setGuiKeyCode(-100);
        module.setKeyCode(-99);
        assertTrue(config.save());

        config.setGuiKeyCode(55);
        module.setKeyCode(66);
        config.loadProfile("mouse");

        assertEquals(-100, config.getGuiKeyCode());
        assertEquals(-99, module.getKeyCode());
    }

    @Test
    public void keyboardKeyCodesStillRoundTripThroughProfiles() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);

        config.setGuiKeyCode(54);
        module.setKeyCode(65);
        assertTrue(config.save());
        assertTrue(config.createProfile("keyboard"));
        config.setGuiKeyCode(55);
        module.setKeyCode(66);
        assertTrue(config.save());

        config.setGuiKeyCode(0);
        module.setKeyCode(0);
        config.loadProfile("keyboard");

        assertEquals(55, config.getGuiKeyCode());
        assertEquals(66, module.getKeyCode());
    }

    @Test
    public void allGuiSettingTypesRoundTripThroughConfig() throws Exception {
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(temporaryFolder.newFolder());

        module.value.setValue(6.0D);
        module.enabledSetting.setValue(true);
        module.mode.setValue("Second");
        module.text.setValue("profile value");
        config.save();

        module.value.setValue(1.0D);
        module.enabledSetting.setValue(false);
        module.mode.setValue("First");
        module.text.setValue("");
        config.load();

        assertEquals(Double.valueOf(6.0D), module.value.getValue());
        assertTrue(module.enabledSetting.getValue());
        assertEquals("Second", module.mode.getValue());
        assertEquals("profile value", module.text.getValue());
    }

    @Test
    public void profilesRestoreTheirOwnModuleStateAndSettings() throws Exception {
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule("Profile test", ModuleSource.CUSTOM);
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(temporaryFolder.newFolder());

        module.value.setValue(7.0D);
        module.setEnabled(true);
        config.saveProfile("pvp");

        module.value.setValue(2.0D);
        module.setEnabled(false);
        config.loadProfile("pvp");

        assertEquals(Double.valueOf(7.0D), module.value.getValue());
        assertTrue(module.isEnabled());
    }

    @Test
    public void sameNamedSourceVariantsKeepIndependentSettings() throws Exception {
        ModuleManager modules = new ModuleManager();
        TestModule slinky = new TestModule("Shared name", ModuleSource.S);
        TestModule augustus = new TestModule("Shared name", ModuleSource.A);
        modules.register(slinky);
        modules.register(augustus);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(temporaryFolder.newFolder());

        slinky.value.setValue(3.0D);
        augustus.value.setValue(8.0D);
        config.save();
        slinky.value.setValue(1.0D);
        augustus.value.setValue(1.0D);
        config.load();

        assertEquals(Double.valueOf(3.0D), slinky.value.getValue());
        assertEquals(Double.valueOf(8.0D), augustus.value.getValue());
    }


    @Test
    public void activeProfilePersistsAcrossManagerRestartAndSupportsRenameDelete() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);
        module.value.setValue(4.0D);
        config.save();

        assertTrue(config.createProfile("creative"));
        module.value.setValue(9.0D);
        config.save();
        assertTrue(config.renameProfile("creative", "main"));
        assertTrue(config.getProfiles().contains("main"));

        ModuleManager restartedModules = new ModuleManager();
        TestModule restartedModule = new TestModule();
        restartedModules.register(restartedModule);
        ConfigManager restarted = new ConfigManager(restartedModules);
        restarted.setDirectory(root);
        restarted.load();
        assertEquals("main", restarted.getActiveProfile());
        assertEquals(Double.valueOf(9.0D), restartedModule.value.getValue());

        restarted.loadProfile("default");
        assertEquals(Double.valueOf(4.0D), restartedModule.value.getValue());
        assertTrue(restarted.deleteProfile("main"));
        assertFalse(restarted.getProfiles().contains("main"));
    }

    @Test
    public void malformedFileDoesNotReplaceExistingRuntimeValues() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);
        module.value.setValue(6.0D);
        config.save();

        File file = new File(new File(root, "steroidsv2"), "config.json");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("{ this is not valid json");
        }
        module.value.setValue(3.0D);
        config.load();
        assertEquals(Double.valueOf(3.0D), module.value.getValue());
    }

    @Test
    public void loadingDefaultProfileDoesNotOverwriteMalformedConfig() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);
        File file = new File(new File(root, "steroidsv2"), "config.json");
        String malformed = "{ this is not valid json";
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(malformed);
        }

        module.value.setValue(3.0D);
        config.loadProfile("default");

        assertEquals(Double.valueOf(3.0D), module.value.getValue());
        assertEquals(malformed, new String(Files.readAllBytes(file.toPath()), "UTF-8"));
    }

    @Test
    public void invalidIndividualSettingDoesNotBlockOtherConfigValues() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);
        File file = new File(new File(root, "steroidsv2"), "config.json");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("{\"guiKeyCode\":29,\"modules\":{\"" + module.getModuleId()
                    + "\":{\"enabled\":true,\"keyCode\":31,\"settings\":{\"Value\":\"broken\"}}}}");
        }
        config.load();
        assertEquals(29, config.getGuiKeyCode());
        assertEquals(31, module.getKeyCode());
        assertTrue(module.isEnabled());
    }

    @Test
    public void guiKeyAndNamedProfileSettingsRoundTrip() throws Exception {
        File root = temporaryFolder.newFolder();
        ModuleManager modules = new ModuleManager();
        TestModule module = new TestModule();
        modules.register(module);
        ConfigManager config = new ConfigManager(modules);
        config.setDirectory(root);
        config.setGuiKeyCode(29);
        module.value.setValue(5.0D);
        assertTrue(config.createProfile("work"));
        module.value.setValue(8.0D);
        assertTrue(config.save());

        ModuleManager restartedModules = new ModuleManager();
        TestModule restartedModule = new TestModule();
        restartedModules.register(restartedModule);
        ConfigManager restarted = new ConfigManager(restartedModules);
        restarted.setDirectory(root);
        restarted.load();
        assertEquals(29, restarted.getGuiKeyCode());
        assertEquals("work", restarted.getActiveProfile());
        assertEquals(Double.valueOf(8.0D), restartedModule.value.getValue());
    }

    private static final class TestModule extends ClientModule {
        private final NumberSetting value =
                addSetting(new NumberSetting("Value", 1.0D, 0.0D, 10.0D, 1.0D));
        private final BooleanSetting enabledSetting =
                addSetting(new BooleanSetting("Enabled setting", false));
        private final ModeSetting mode =
                addSetting(new ModeSetting("Mode", "First", "First", "Second"));
        private final StringSetting text =
                addSetting(new StringSetting("Text", ""));

        private TestModule() {
            this("Config test", ModuleSource.CUSTOM);
        }

        private TestModule(String name, ModuleSource source) {
            super(name, "Temporary config test module", ModuleCategory.MISC, source);
        }
    }
}
