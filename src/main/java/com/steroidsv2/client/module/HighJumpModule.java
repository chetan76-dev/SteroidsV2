package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class HighJumpModule extends ClientModule {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Jump multiplier", 1.5, 1.05, 2.5, 0.05));

    public HighJumpModule(ModuleSource source) {
        super("High Jump", "Increases jump height when jump is pressed on the ground.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.onGround && mc.gameSettings.keyBindJump.isKeyDown()
                && !mc.thePlayer.isInWater() && !mc.thePlayer.isInLava()) {
            mc.thePlayer.jump();
            mc.thePlayer.motionY *= multiplier.getValue();
        }
    }
}
