package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class ModuleLifecycleTest {
    @Test
    public void disableHookReleasesModuleOwnedTemporaryState() {
        CleanupModule module = new CleanupModule();

        module.onEnable();
        assertTrue(module.temporaryStateOwned);

        module.onDisable();
        assertFalse(module.temporaryStateOwned);
    }

    public static final class CleanupModule extends ClientModule {
        private boolean temporaryStateOwned;

        private CleanupModule() {
            super("Lifecycle test", "Test module cleanup contract",
                    ModuleCategory.MISC, ModuleSource.CUSTOM);
        }

        @Override
        public void onEnable() {
            temporaryStateOwned = true;
        }

        @Override
        public void onDisable() {
            temporaryStateOwned = false;
        }
    }
}
