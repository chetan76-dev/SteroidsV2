package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class AutoJumpRunModule extends ClientModule {
    private final BooleanSetting autoSprint = addSetting(
            new BooleanSetting("Auto sprint", true));

    public AutoJumpRunModule(ModuleSource source) {
        super("Auto Jump and Run", "Automatically jumps and sprints while moving forward.",
                ModuleCategory.FUN, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!mc.gameSettings.keyBindForward.isKeyDown() || mc.thePlayer.isSneaking()) return;
        if (autoSprint.getValue() && mc.thePlayer.getFoodStats().getFoodLevel() > 6) {
            mc.thePlayer.setSprinting(true);
        }
        if (mc.thePlayer.onGround && !mc.thePlayer.isCollidedHorizontally) {
            mc.thePlayer.jump();
        }
    }
}
