package com.steroidsv2.client.module;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class ModuleLifecycleTest {
    @Test
    public void eventListenerStopsReceivingEventsAfterDisable() {
        ListeningModule module = new ListeningModule();
        MinecraftForge.EVENT_BUS.post(new ProbeEvent());
        assertEquals(0, module.eventCount);

        try {
            // Existing modules own their Forge subscription cleanup in these hooks.
            module.onEnable();
            MinecraftForge.EVENT_BUS.post(new ProbeEvent());
            assertEquals(1, module.eventCount);

            module.onDisable();
            MinecraftForge.EVENT_BUS.post(new ProbeEvent());
            assertEquals("Disabled module must unregister its event listener", 1, module.eventCount);
        } finally {
            module.onDisable();
        }
    }

