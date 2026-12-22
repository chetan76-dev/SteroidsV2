package com.steroidsv2.client.core;

import net.minecraft.client.settings.KeyBinding;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class KeybindManagerTest {
    @Test
    public void appliesConfiguredKeyboardKeyToRegisteredBinding() {
        KeyBinding binding = new KeyBinding("key.test.profile_keyboard", 41,
                "key.categories.misc");

        KeybindManager.applyKeyCode(binding, 77);

        assertEquals(77, binding.getKeyCode());
    }

    @Test
    public void appliesConfiguredMouseKeyToRegisteredBinding() {
        KeyBinding binding = new KeyBinding("key.test.profile_mouse", -100,
                "key.categories.misc");

        KeybindManager.applyKeyCode(binding, -99);

        assertEquals(-99, binding.getKeyCode());
    }

    @Test
    public void mapsMouseButtonsToMinecraftBindingCodes() {
        assertEquals(-100, KeybindManager.mouseButtonKeyCode(0));
        assertEquals(-99, KeybindManager.mouseButtonKeyCode(1));
        assertEquals(-98, KeybindManager.mouseButtonKeyCode(2));
    }

    @Test
    public void ignoresMissingBinding() {
        KeybindManager.applyKeyCode(null, 77);
    }
}
