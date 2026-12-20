package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class StrafeModule extends ClientModule {
    private final NumberSetting acceleration = addSetting(
            new NumberSetting("Acceleration", 0.025, 0.005, 0.08, 0.005));
    private final BooleanSetting airOnly = addSetting(
            new BooleanSetting("Air only", true));

    public StrafeModule(ModuleSource source) {
        super("Strafe", "Adds configurable directional acceleration while moving.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) return;
        if (airOnly.getValue() && mc.thePlayer.onGround) return;
        mc.thePlayer.moveFlying(mc.thePlayer.moveStrafing, mc.thePlayer.moveForward,
                acceleration.getValue().floatValue());
    }
}
