package com.steroidsv2.client.module;

import net.minecraft.client.settings.KeyBinding;

/** Reads Minecraft's current state for a configured keyboard or mouse binding. */
final class KeyBindingState {
    private KeyBindingState() { }

    static boolean isPressed(KeyBinding binding) {
        return binding != null && binding.isKeyDown();
    }
}
