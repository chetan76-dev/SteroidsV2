package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.Setting;
import com.steroidsv2.client.setting.StringSetting;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class ModuleCatalogueTest {
    @Test
    public void implementedCombatVariantsRemainSeparate() {
        ModuleManager manager = new ModuleManager();
        ModuleCatalogue.register(manager);

        assertNotNull(manager.find("Aim Assist", ModuleSource.S));
        assertNotNull(manager.find("Aim Assist", ModuleSource.A));
        assertNotNull(manager.find("AutoClicker", ModuleSource.S));
        assertNotNull(manager.find("AutoClicker", ModuleSource.A));
        assertNotNull(manager.find("Auto Block", ModuleSource.S));
        assertNotNull(manager.find("Auto Block", ModuleSource.A));
        assertNotNull(manager.find("Velocity", ModuleSource.S));
        assertNotNull(manager.find("Velocity", ModuleSource.A));
    }

    @Test
    public void allRegisteredModulesHaveUniqueIdsAndGuiEditableSettings() {
        ModuleManager manager = new ModuleManager();
        ModuleCatalogue.register(manager);
        Set<String> moduleIds = new HashSet<String>();

        for (ClientModule module : manager.getModules()) {
            assertNotNull(module.getName());
            assertFalse(module.getName().trim().isEmpty());
            assertNotNull(module.getCategory());
            assertNotNull(module.getSource());
            assertTrue(module.getModuleId().endsWith("@" + module.getSource().name()));
            assertTrue("Duplicate module id: " + module.getName(),
                    moduleIds.add(module.getSource().name() + ":" + module.getName().toLowerCase(java.util.Locale.ROOT)));

            Set<String> settingNames = new HashSet<String>();
            for (Setting<?> setting : module.getSettings()) {
                assertNotNull(setting);
                assertNotNull(setting.getName());
                assertFalse(setting.getName().trim().isEmpty());
                assertTrue("Duplicate setting on " + module.getName() + ": " + setting.getName(),
                        settingNames.add(setting.getName().toLowerCase(java.util.Locale.ROOT)));
                assertTrue("No GUI editor for setting " + setting.getName() + " on " + module.getName(),
                        setting instanceof BooleanSetting || setting instanceof ModeSetting
                                || setting instanceof NumberSetting || setting instanceof StringSetting);
            }
        }
        assertTrue("Every legacy registration should have a descriptor",
                manager.getDescriptors().size() == manager.getModules().size());
        for (ModuleDescriptor descriptor : manager.getDescriptors()) {
            assertNotNull(manager.findById(descriptor.getId()));
        }
    }

    @Test
    public void incompleteModulesAreNotRegisteredAsToggleableNoOps() {
        ModuleManager manager = new ModuleManager();
        ModuleCatalogue.register(manager);

        assertNull(manager.find("Reach", ModuleSource.S));
        assertNull(manager.find("Piercing", ModuleSource.S));
        assertNull(manager.find("TP Aura", ModuleSource.A));
        assertNull(manager.find("No Slow", ModuleSource.S));
        assertNull(manager.find("No Slow", ModuleSource.A));
        assertNull(manager.find("No Fall", ModuleSource.S));
        assertNull(manager.find("No Fall", ModuleSource.A));
        assertNull(manager.find("Criticals", ModuleSource.S));
        assertNull(manager.find("Criticals", ModuleSource.A));
        assertNull(manager.find("Ghost Hand", ModuleSource.S));
        assertNull(manager.find("AutoWater", ModuleSource.A));
        assertNull(manager.find("Shuffle Mode", ModuleSource.A));
        assertNull(manager.find("Alt Manager", ModuleSource.CUSTOM));
    }
}
