package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Keeps physical movement inputs active while a GUI is open. */
public final class InvWalkModule extends ClientModule {
    public InvWalkModule(String name, ModuleSource source) {
        super(name, "Allows movement keys to work while inventory and other GUIs are open.",
                ModuleCategory.MOVEMENT, source);
    }

    public InvWalkModule(ModuleSource source) {
        this("Inv Walk", source);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null || mc.thePlayer == null || mc.currentScreen == null) {
            return;
        }
        sync(mc.gameSettings.keyBindForward);
        sync(mc.gameSettings.keyBindBack);
        sync(mc.gameSettings.keyBindLeft);
        sync(mc.gameSettings.keyBindRight);
        sync(mc.gameSettings.keyBindJump);
        sync(mc.gameSettings.keyBindSneak);
        sync(mc.gameSettings.keyBindSprint);
    }

    private void sync(KeyBinding binding) {
        int code = binding.getKeyCode();
        boolean down = code < 0 ? Mouse.isButtonDown(code + 100)
                : code != 0 && Keyboard.isKeyDown(code);
        KeyBinding.setKeyBindState(code, down);
    }
}
