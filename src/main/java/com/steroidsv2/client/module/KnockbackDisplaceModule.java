package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public final class KnockbackDisplaceModule extends ClientModule {
    private final NumberSetting strength = addSetting(
            new NumberSetting("Displace strength", 0.35, 0.05, 1.0, 0.05));
    private int previousHurtTime;

    public KnockbackDisplaceModule(ModuleSource source) {
        super("Knockback Displace", "Adjusts horizontal knockback away from the nearest player.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { previousHurtTime = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        int hurt = mc.thePlayer.hurtTime;
        if (hurt > 0 && previousHurtTime == 0) {
            EntityPlayer nearest = null;
            double distance = 6.0D;
            for (Object object : mc.theWorld.playerEntities) {
                if (!(object instanceof EntityPlayer)) continue;
                EntityPlayer candidate = (EntityPlayer) object;
                if (candidate == mc.thePlayer || candidate.isDead) continue;
                double d = mc.thePlayer.getDistanceToEntity(candidate);
                if (d < distance) { distance = d; nearest = candidate; }
            }
            if (nearest != null) {
                double dx = mc.thePlayer.posX - nearest.posX;
                double dz = mc.thePlayer.posZ - nearest.posZ;
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 0.001D) {
                    mc.thePlayer.motionX = dx / length * strength.getValue();
                    mc.thePlayer.motionZ = dz / length * strength.getValue();
                }
            }
        }
        previousHurtTime = hurt;
    }
}
