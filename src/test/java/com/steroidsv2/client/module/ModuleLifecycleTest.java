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
            module.setEnabled(true);
            MinecraftForge.EVENT_BUS.post(new ProbeEvent());
            assertEquals(1, module.eventCount);

            module.setEnabled(true);
            MinecraftForge.EVENT_BUS.post(new ProbeEvent());
            assertEquals("Repeated enable must not duplicate the listener", 2, module.eventCount);

            module.setEnabled(false);
            MinecraftForge.EVENT_BUS.post(new ProbeEvent());
            assertEquals("Disabled module must unregister its event listener", 2, module.eventCount);
        } finally {
            module.setEnabled(false);
        }
    }

    public static final class ListeningModule extends ClientModule {
        private int eventCount;

        private ListeningModule() {
            super("Lifecycle test", "Test module event cleanup",
                    ModuleCategory.MISC, ModuleSource.CUSTOM);
        }

        @Override
        public void onEnable() {
            MinecraftForge.EVENT_BUS.register(this);
        }

        @Override
        public void onDisable() {
            MinecraftForge.EVENT_BUS.unregister(this);
        }

        @SubscribeEvent
        public void onProbe(ProbeEvent event) {
            eventCount++;
        }
    }

    public static final class ProbeEvent extends Event { }
}
