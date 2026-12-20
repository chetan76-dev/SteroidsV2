package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

public final class InstantStopModule extends ClientModule {
    public InstantStopModule(ModuleSource source) {
        this("Instant Stop", source);
    }

    public InstantStopModule(String name, ModuleSource source) {
        super(name, "Stops horizontal momentum when movement keys are released.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!mc.gameSettings.keyBindForward.isKeyDown()
                && !mc.gameSettings.keyBindBack.isKeyDown()
                && !mc.gameSettings.keyBindLeft.isKeyDown()
                && !mc.gameSettings.keyBindRight.isKeyDown()) {
            mc.thePlayer.motionX = 0.0D;
            mc.thePlayer.motionZ = 0.0D;
        }
    }
}
