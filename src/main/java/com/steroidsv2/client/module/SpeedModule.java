package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class SpeedModule extends ClientModule {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Multiplier", 1.12, 1.01, 1.5, 0.01));

    public SpeedModule(ModuleSource source) {
        super("Speed", "Applies a configurable horizontal movement boost.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) return;
        if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isOnLadder()) return;
        double factor = multiplier.getValue();
        mc.thePlayer.motionX *= factor;
        mc.thePlayer.motionZ *= factor;
    }
}
