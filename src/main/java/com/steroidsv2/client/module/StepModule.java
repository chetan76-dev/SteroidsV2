package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;

public final class StepModule extends ClientModule {
    private final NumberSetting height = addSetting(
            new NumberSetting("Step height", 1.0, 0.6, 2.5, 0.1));
    private float previousHeight = 0.6F;
    private EntityPlayerSP trackedPlayer;

    public StepModule(ModuleSource source) {
        super("Step", "Allows stepping up blocks without jumping.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override public void onEnable() {
        capturePlayer(Minecraft.getMinecraft().thePlayer);
    }

    @Override public void onDisable() {
        restoreTrackedPlayer();
    }

    @Override public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            restoreTrackedPlayer();
            return;
        }
        if (trackedPlayer != mc.thePlayer) {
            restoreTrackedPlayer();
            capturePlayer(mc.thePlayer);
        }
        mc.thePlayer.stepHeight = height.getValue().floatValue();
    }

    private void capturePlayer(EntityPlayerSP player) {
        trackedPlayer = player;
        if (player != null) previousHeight = player.stepHeight;
    }

    private void restoreTrackedPlayer() {
        if (trackedPlayer != null) trackedPlayer.stepHeight = previousHeight;
        trackedPlayer = null;
    }
}
