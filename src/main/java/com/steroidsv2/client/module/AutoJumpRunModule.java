package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

public final class AutoJumpRunModule extends ClientModule {
    public AutoJumpRunModule(ModuleSource source) {
        super("Auto Jump and Run", "Automatically runs forward and jumps.",
                ModuleCategory.FUN, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        boolean active = mc.thePlayer != null && mc.theWorld != null && mc.currentScreen == null;
        if (active) {
            KeyBindAccess.setPressed(mc.gameSettings.keyBindForward, true);
            if (mc.thePlayer.onGround && !mc.thePlayer.isSneaking()) mc.thePlayer.jump();
        } else {
            KeyBindAccess.restorePhysicalState(mc.gameSettings.keyBindForward);
        }
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) KeyBindAccess.restorePhysicalState(mc.gameSettings.keyBindForward);
    }
}
