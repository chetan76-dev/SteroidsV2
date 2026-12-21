package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;

public final class KeepSprintModule extends ClientModule {
    private final BooleanSetting requireForward = addSetting(
            new BooleanSetting("Require forward", true));
    private final BooleanSetting requireFood = addSetting(
            new BooleanSetting("Require food", true));
    private EntityPlayerSP forcedPlayer;
    private boolean ownsSprint;

    public KeepSprintModule(ModuleSource source) {
        super("Keep Sprint", "Maintains sprint during eligible forward movement without leaving sprint latched.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override public void onDisable() {
        releaseOwnedSprint();
    }

    @Override public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != forcedPlayer && ownsSprint) releaseOwnedSprint();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            releaseOwnedSprint();
            return;
        }
        boolean eligible = !mc.thePlayer.isSneaking() && !mc.thePlayer.isCollidedHorizontally
                && (!requireForward.getValue() || mc.gameSettings.keyBindForward.isKeyDown())
                && (!requireFood.getValue() || mc.thePlayer.capabilities.isFlying
                    || mc.thePlayer.getFoodStats().getFoodLevel() > 6)
                && mc.thePlayer.moveForward > 0.0F;
        if (!eligible) {
            releaseOwnedSprint();
            return;
        }
        if (!mc.thePlayer.isSprinting() && !mc.gameSettings.keyBindSprint.isKeyDown()) {
            mc.thePlayer.setSprinting(true);
            forcedPlayer = mc.thePlayer;
            ownsSprint = true;
        }
    }

    private void releaseOwnedSprint() {
        Minecraft mc = Minecraft.getMinecraft();
        if (ownsSprint && forcedPlayer != null && mc.gameSettings != null
                && !mc.gameSettings.keyBindSprint.isKeyDown()) {
            forcedPlayer.setSprinting(false);
        }
        forcedPlayer = null;
        ownsSprint = false;
    }
}
