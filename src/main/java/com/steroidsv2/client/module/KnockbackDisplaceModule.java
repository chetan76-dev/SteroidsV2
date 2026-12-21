package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public final class KnockbackDisplaceModule extends ClientModule {
    private final NumberSetting strength = addSetting(
            new NumberSetting("Displace strength", 0.35, 0.05, 1.0, 0.05));
    private final NumberSetting range = addSetting(
            new NumberSetting("Target range", 6.0, 1.0, 12.0, 0.5));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private int previousHurtTime;
    private int playerEntityId = -1;

    public KnockbackDisplaceModule(ModuleSource source) {
        super("Knockback Displace", "Adjusts horizontal knockback away from the nearest player.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        previousHurtTime = 0;
        playerEntityId = -1;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            previousHurtTime = 0;
            playerEntityId = -1;
            return;
        }
        if (playerEntityId != mc.thePlayer.getEntityId()) {
            playerEntityId = mc.thePlayer.getEntityId();
            previousHurtTime = 0;
        }
        int hurt = mc.thePlayer.hurtTime;
        if (hurt > 0 && previousHurtTime == 0) {
            EntityPlayer nearest = null;
            double distance = range.getValue();
            for (Object object : mc.theWorld.playerEntities) {
                if (!(object instanceof EntityPlayer)) continue;
                EntityPlayer candidate = (EntityPlayer) object;
                if (candidate == mc.thePlayer || candidate.isDead || !candidate.isEntityAlive()) continue;
                if (TargetFilters.isFriend(candidate.getName())
                        || TargetFilters.isTeammate(candidate)
                        || TargetFilters.isBot(candidate)
                        || (TargetFilters.ignoreInvisible && candidate.isInvisible())) continue;
                if (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(candidate)) continue;
                double d = mc.thePlayer.getDistanceToEntity(candidate);
                if (d < distance) { distance = d; nearest = candidate; }
            }
            if (nearest != null) {
                double dx = mc.thePlayer.posX - nearest.posX;
                double dz = mc.thePlayer.posZ - nearest.posZ;
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 0.001D) {
                    // Add a small directional impulse instead of replacing the
                    // server-provided knockback vector outright.
                    mc.thePlayer.motionX += dx / length * strength.getValue();
                    mc.thePlayer.motionZ += dz / length * strength.getValue();
                }
            }
        }
        previousHurtTime = hurt;
    }
}
