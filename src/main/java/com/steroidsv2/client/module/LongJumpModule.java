package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class LongJumpModule extends ClientModule {
    private final NumberSetting boost = addSetting(
            new NumberSetting("Horizontal boost", 0.45, 0.1, 0.9, 0.05));

    public LongJumpModule(ModuleSource source) {
        super("Long Jump", "Adds a forward horizontal boost to ground jumps.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!mc.thePlayer.onGround || !mc.gameSettings.keyBindJump.isKeyDown()
                || (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F)) return;
        float forward = mc.thePlayer.moveForward;
        float strafe = mc.thePlayer.moveStrafing;
        float yaw = mc.thePlayer.rotationYaw;
        if (forward != 0.0F) {
            if (strafe > 0.0F) yaw += forward > 0.0F ? -45.0F : 45.0F;
            else if (strafe < 0.0F) yaw += forward > 0.0F ? 45.0F : -45.0F;
            strafe = 0.0F;
            forward = forward > 0.0F ? 1.0F : -1.0F;
        }
        mc.thePlayer.jump();
        double radians = Math.toRadians(yaw);
        double directionX = -Math.sin(radians) * forward + Math.cos(radians) * strafe;
        double directionZ = Math.cos(radians) * forward + Math.sin(radians) * strafe;
        double magnitude = Math.sqrt(directionX * directionX + directionZ * directionZ);
        if (magnitude > 0.0D) {
            mc.thePlayer.motionX = directionX / magnitude * boost.getValue();
            mc.thePlayer.motionZ = directionZ / magnitude * boost.getValue();
        }
    }
}
