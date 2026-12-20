package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class AutoJumpModule extends ClientModule {
    private final BooleanSetting requireForward = addSetting(
            new BooleanSetting("Require forward", true));

    public AutoJumpModule(ModuleSource source) {
        super("Auto Jump", "Automatically jumps while moving on the ground.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.onGround && !mc.thePlayer.isSneaking()
                && (!requireForward.getValue() || mc.gameSettings.keyBindForward.isKeyDown())) {
            mc.thePlayer.jump();
        }
    }
}
