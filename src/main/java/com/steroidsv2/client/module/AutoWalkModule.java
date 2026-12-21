package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

public final class AutoWalkModule extends ClientModule {
    public AutoWalkModule(ModuleSource source) {
        super("Auto Walk", "Holds forward movement while enabled.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            KeyBindAccess.setPressed(mc.gameSettings.keyBindForward,
                    mc.thePlayer != null && mc.theWorld != null && mc.currentScreen == null);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) KeyBindAccess.restorePhysicalState(mc.gameSettings.keyBindForward);
    }
}
