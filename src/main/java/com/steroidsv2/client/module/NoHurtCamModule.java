package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

/** Clears the local hurt timer to suppress the vanilla hurt-camera shake. */
public final class NoHurtCamModule extends ClientModule {
    public NoHurtCamModule(ModuleSource source) {
        super("No Hurt Cam", "Suppresses the vanilla camera hurt animation.",
                ModuleCategory.RENDER, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        mc.thePlayer.hurtTime = 0;
        mc.thePlayer.maxHurtTime = 0;
    }
}
