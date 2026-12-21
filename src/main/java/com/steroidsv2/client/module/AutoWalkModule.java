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
        if (mc.gameSettings == null) return;
        boolean active = mc.thePlayer != null && mc.theWorld != null && mc.currentScreen == null;
        if (active) KeyBindAccess.setPressed(mc.gameSettings.keyBindForward, true);
        else KeyBindAccess.restorePhysicalState(mc.gameSettings.keyBindForward);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) KeyBindAccess.restorePhysicalState(mc.gameSettings.keyBindForward);
    }
}
