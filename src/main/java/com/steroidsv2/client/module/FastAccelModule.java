package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class FastAccelModule extends ClientModule {
    private final NumberSetting acceleration = addSetting(
            new NumberSetting("Acceleration", 0.035, 0.005, 0.1, 0.005));
    private final BooleanSetting groundOnly = addSetting(
            new BooleanSetting("Ground only", true));

    public FastAccelModule(ModuleSource source) {
        super("Fast Accel", "Adds extra horizontal acceleration while moving.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) return;
        if (groundOnly.getValue() && !mc.thePlayer.onGround) return;
        mc.thePlayer.moveFlying(mc.thePlayer.moveStrafing, mc.thePlayer.moveForward,
                acceleration.getValue().floatValue());
    }
}
