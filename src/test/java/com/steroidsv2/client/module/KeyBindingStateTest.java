package com.steroidsv2.client.module;

import net.minecraft.client.settings.KeyBinding;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KeyBindingStateTest {
    @Test
    public void readsTheConfiguredBindingState() {
        int keyCode = 77;
        KeyBinding binding = new KeyBinding("key.test.configured_input", keyCode,
                "key.categories.misc");
        try {
            KeyBinding.setKeyBindState(keyCode, true);
            assertTrue(KeyBindingState.isPressed(binding));
            KeyBinding.setKeyBindState(keyCode, false);
            assertFalse(KeyBindingState.isPressed(binding));
        } finally {
            KeyBinding.setKeyBindState(keyCode, false);
        }
    }

    @Test
    public void readsAConfiguredMouseBindingState() {
        int mouseKeyCode = -99;
        KeyBinding binding = new KeyBinding("key.test.configured_mouse_input", mouseKeyCode,
                "key.categories.misc");
        try {
            KeyBinding.setKeyBindState(mouseKeyCode, true);
            assertTrue(KeyBindingState.isPressed(binding));
            KeyBinding.setKeyBindState(mouseKeyCode, false);
            assertFalse(KeyBindingState.isPressed(binding));
        } finally {
            KeyBinding.setKeyBindState(mouseKeyCode, false);
        }
    }

    @Test
    public void nullBindingIsNotPressed() {
        assertFalse(KeyBindingState.isPressed(null));
    }
}
