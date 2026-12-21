package com.steroidsv2.client.module;

import net.minecraft.client.settings.KeyBinding;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AugustusAutoBlockModuleTest {
    @Test
    public void useKeyStateFollowsConfiguredKeyBinding() {
        int keyCode = 77;
        KeyBinding binding = new KeyBinding("key.test.autoblock_use", keyCode,
                "key.categories.misc");
        try {
            KeyBinding.setKeyBindState(keyCode, true);
            assertTrue(AugustusAutoBlockModule.isKeyBindingPressed(binding));
            KeyBinding.setKeyBindState(keyCode, false);
            assertFalse(AugustusAutoBlockModule.isKeyBindingPressed(binding));
        } finally {
            KeyBinding.setKeyBindState(keyCode, false);
        }
    }

    @Test
    public void nullBindingIsNotPressed() {
        assertFalse(AugustusAutoBlockModule.isKeyBindingPressed(null));
    }
}
