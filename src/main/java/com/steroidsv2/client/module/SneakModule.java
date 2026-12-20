package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

public final class SneakModule extends ClientModule {
    public SneakModule(ModuleSource source) {
        super("Sneak", "Holds the sneak key while enabled.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            mc.gameSettings.keyBindSneak.pressed = mc.thePlayer != null
                    && mc.theWorld != null && mc.currentScreen == null;
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) mc.gameSettings.keyBindSneak.pressed = false;
    }
}
