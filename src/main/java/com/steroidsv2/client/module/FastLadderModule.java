package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class FastLadderModule extends ClientModule {
    private final NumberSetting climbSpeed = addSetting(
            new NumberSetting("Climb speed", 0.2873, 0.1, 0.5, 0.01));

    public FastLadderModule(ModuleSource source) {
        super("Fast Ladder", "Increases upward movement while climbing ladders.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.isOnLadder() && mc.gameSettings.keyBindForward.isKeyDown()) {
            mc.thePlayer.motionY = Math.max(mc.thePlayer.motionY, climbSpeed.getValue());
        }
    }
}
