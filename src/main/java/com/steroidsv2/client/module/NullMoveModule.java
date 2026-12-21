package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * Resolves opposing movement keys by keeping the direction pressed most recently.
 * This prevents forward+back and left+right from cancelling each other.
 */
public final class NullMoveModule extends ClientModule {
    private boolean previousForward;
    private boolean previousBack;
    private boolean previousLeft;
    private boolean previousRight;
    private boolean preferForward = true;
    private boolean preferLeft = true;

    public NullMoveModule(ModuleSource source) {
        super("Null Move", "Resolves opposing movement keys using the most recently pressed direction.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            resetTracking();
            return;
        }

        boolean forward = down(mc.gameSettings.keyBindForward);
        boolean back = down(mc.gameSettings.keyBindBack);
        boolean left = down(mc.gameSettings.keyBindLeft);
        boolean right = down(mc.gameSettings.keyBindRight);

        if (forward && !previousForward) preferForward = true;
        if (back && !previousBack) preferForward = false;
        if (left && !previousLeft) preferLeft = true;
        if (right && !previousRight) preferLeft = false;

        previousForward = forward;
        previousBack = back;
        previousLeft = left;
        previousRight = right;

        if (forward && back) {
            mc.thePlayer.movementInput.moveForward = preferForward ? 1.0F : -1.0F;
        }
        if (left && right) {
            mc.thePlayer.movementInput.moveStrafe = preferLeft ? 1.0F : -1.0F;
        }
    }

    @Override
    public void onDisable() {
        resetTracking();
    }

    private boolean down(KeyBinding binding) {
        int code = binding.getKeyCode();
        if (code >= 0) return Keyboard.isKeyDown(code);
        return org.lwjgl.input.Mouse.isButtonDown(code + 100);
    }

    private void resetTracking() {
        previousForward = previousBack = previousLeft = previousRight = false;
        preferForward = true;
        preferLeft = true;
    }
}
