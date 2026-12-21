package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public final class ModuleManagerTest {
    @Test
    public void existingVSourceIdRemainsSupported() {
        ModuleManager manager = new ModuleManager();
        ModuleDescriptor descriptor = new ModuleDescriptor("V provenance", ModuleCategory.MISC,
                ModuleSource.V, new ModuleFactory() {
            @Override public ClientModule create(ModuleContext context) {
                return new ClientModule("V provenance", "Existing source id", ModuleCategory.MISC, ModuleSource.V) { };
            }
        });
        ClientModule module = manager.register(descriptor);
        assertEquals("V provenance@V", descriptor.getId());
        assertEquals(descriptor.getId(), module.getModuleId());
    }

    @Test
    public void sameModuleNameCanHaveIndependentSourceVariants() {
        ModuleManager manager = new ModuleManager();
        manager.register(module("Aim Assist", ModuleSource.S));
        manager.register(module("Aim Assist", ModuleSource.A));

        assertEquals(2, manager.getModules(ModuleCategory.COMBAT).size());
        assertNotNull(manager.find("aim assist", ModuleSource.S));
        assertNotNull(manager.find("AIM ASSIST", ModuleSource.A));
    }

    @Test
    public void descriptorFactoryReceivesContextAndRegistersItsModuleOnce() {
        final ModuleManager manager = new ModuleManager();
        final int[] calls = {0};
        ModuleDescriptor descriptor = new ModuleDescriptor("Factory module", ModuleCategory.MISC,
                ModuleSource.CUSTOM, new ModuleFactory() {
            @Override public ClientModule create(ModuleContext context) {
                calls[0]++;
                assertSame(manager, context.getModuleManager());
                assertEquals("Factory module@CUSTOM", context.getDescriptor().getId());
                return new ClientModule("Factory module", "Test", ModuleCategory.MISC, ModuleSource.CUSTOM) { };
            }
        });

        ClientModule created = manager.register(descriptor);
        assertEquals(1, calls[0]);
        assertSame(descriptor, manager.getDescriptors().get(0));
        assertSame(created, manager.findById("Factory module@CUSTOM"));
        assertNotNull(created.getContext());
    }

    @Test
    public void duplicateDescriptorIsRejectedBeforeFactoryRuns() {
        ModuleManager manager = new ModuleManager();
        manager.register(module("Velocity", ModuleSource.S));
        final int[] calls = {0};
        try {
            manager.register(new ModuleDescriptor("velocity", ModuleCategory.COMBAT, ModuleSource.S,
                    new ModuleFactory() {
                        @Override public ClientModule create(ModuleContext context) {
                            calls[0]++;
                            return module("velocity", ModuleSource.S);
                        }
                    }));
            fail("Expected duplicate module/source to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Duplicate module/source: velocity [S]", expected.getMessage());
            assertEquals(0, calls[0]);
        }
    }

    @Test
    public void factoryCannotRegisterSameInstanceTwice() {
        ModuleManager manager = new ModuleManager();
        final ClientModule shared = module("Shared", ModuleSource.CUSTOM);
        manager.register(new ModuleDescriptor("Shared", ModuleCategory.COMBAT, ModuleSource.CUSTOM,
                new ModuleFactory() {
                    @Override public ClientModule create(ModuleContext context) { return shared; }
                }));
        try {
            manager.register(new ModuleDescriptor("Shared copy", ModuleCategory.COMBAT, ModuleSource.CUSTOM,
                    new ModuleFactory() {
                        @Override public ClientModule create(ModuleContext context) { return shared; }
                    }));
            fail("Expected reused instance to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Module instance is already registered: Shared@CUSTOM", expected.getMessage());
        }
    }

    @Test
    public void mismatchedFactoryMetadataIsRejected() {
        ModuleManager manager = new ModuleManager();
        try {
            manager.register(new ModuleDescriptor("Expected", ModuleCategory.MISC, ModuleSource.S,
                    new ModuleFactory() {
                        @Override public ClientModule create(ModuleContext context) {
                            return module("Different", ModuleSource.S);
                        }
                    }));
            fail("Expected metadata mismatch to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Factory metadata does not match descriptor: Expected@S", expected.getMessage());
        }
        assertEquals(0, manager.getModules().size());
    }

    private static ClientModule module(String name, ModuleSource source) {
        return new ClientModule(name, "Test module", ModuleCategory.COMBAT, source) { };
    }
}
