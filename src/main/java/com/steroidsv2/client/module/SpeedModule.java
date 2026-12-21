package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;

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
        // Keep the boost bounded instead of multiplying horizontal motion
        // indefinitely on every client tick.
        double sprintFactor = mc.thePlayer.isSprinting() ? 1.3D : 1.0D;
        double potionFactor = mc.thePlayer.isPotionActive(Potion.moveSpeed)
                ? 1.0D + 0.2D * (mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1)
                : 1.0D;
        double maximum = 0.2873D * factor * sprintFactor * potionFactor;
        double speedSquared = mc.thePlayer.motionX * mc.thePlayer.motionX
                + mc.thePlayer.motionZ * mc.thePlayer.motionZ;
        if (speedSquared > maximum * maximum) {
            double scale = maximum / Math.sqrt(speedSquared);
            mc.thePlayer.motionX *= scale;
            mc.thePlayer.motionZ *= scale;
        }
    }
}
