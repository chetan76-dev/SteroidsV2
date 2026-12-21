package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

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
        assertNull(manager.find("Ghost Hand", ModuleSource.S));
        assertNull(manager.find("Shuffle Mode", ModuleSource.A));
        assertNull(manager.find("Alt Manager", ModuleSource.CUSTOM));
    }
}
