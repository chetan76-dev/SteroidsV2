package com.steroidsv2.client.module;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.lang.reflect.Field;

final class KeyBindAccess {
    private static Field pressedField;
    private KeyBindAccess() { }

    static void restorePhysicalState(KeyBinding binding) {
        if (binding == null) return;
        int code = binding.getKeyCode();
        boolean down = code > 0 ? Keyboard.isKeyDown(code)
                : code <= -100 && Mouse.isButtonDown(-code - 100);
        setPressed(binding, down);
    }

    static void setPressed(KeyBinding binding, boolean pressed) {
        try {
            if (pressedField == null) {
                try { pressedField = KeyBinding.class.getDeclaredField("pressed"); }
                catch (NoSuchFieldException ignored) {
                    pressedField = KeyBinding.class.getDeclaredField("field_74513_e");
                }
                pressedField.setAccessible(true);
            }
            pressedField.setBoolean(binding, pressed);
        } catch (ReflectiveOperationException ignored) { }
    }
}
