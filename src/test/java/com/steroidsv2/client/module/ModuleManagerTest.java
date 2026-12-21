package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public final class ModuleManagerTest {
    @Test
    public void sameModuleNameCanHaveIndependentSourceVariants() {
        ModuleManager manager = new ModuleManager();
        ClientModule slinky = module("Aim Assist", ModuleSource.S);
        ClientModule augustus = module("Aim Assist", ModuleSource.A);

        manager.register(slinky);
        manager.register(augustus);

        assertEquals(2, manager.getModules(ModuleCategory.COMBAT).size());
        assertNotNull(manager.find("aim assist", ModuleSource.S));
        assertNotNull(manager.find("AIM ASSIST", ModuleSource.A));
    }

    @Test
    public void duplicateNameAndSourceIsRejectedCaseInsensitively() {
        ModuleManager manager = new ModuleManager();
        manager.register(module("Velocity", ModuleSource.S));

        try {
            manager.register(module("velocity", ModuleSource.S));
            fail("Expected duplicate module/source to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Duplicate module/source: velocity [S]", expected.getMessage());
        }
    }

    private static ClientModule module(String name, ModuleSource source) {
        return new ClientModule(name, "Test module",
                ModuleCategory.COMBAT, source) { };
    }
}
