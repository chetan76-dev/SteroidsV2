package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.MovingObjectPosition;

public final class AntiFireballModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 5.0, 1.0, 8.0, 0.25));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 2.0, 0.0, 10.0, 1.0));
    private final NumberSetting pathTolerance = addSetting(
            new NumberSetting("Path tolerance", 1.5, 0.5, 3.0, 0.25));
    private final NumberSetting predictionTicks = addSetting(
            new NumberSetting("Prediction (ticks)", 10.0, 1.0, 20.0, 1.0));
    private final BooleanSetting requireClick = addSetting(
            new BooleanSetting("Require left click", false));
    private int cooldown;
    private int playerEntityId = -1;

    public AntiFireballModule(ModuleSource source) {
        super("Anti Fireball", "Automatically hits incoming fireballs whose path is aimed near you.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        cooldown = 0;
        playerEntityId = -1;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            cooldown = 0;
            playerEntityId = -1;
            return;
        }
        if (playerEntityId != mc.thePlayer.getEntityId()) {
            playerEntityId = mc.thePlayer.getEntityId();
            cooldown = 0;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (mc.currentScreen != null
                || (requireClick.getValue() && !KeyBindingState.isPressed(mc.gameSettings.keyBindAttack))) return;

        EntityFireball best = null;
        double bestDistance = Double.MAX_VALUE;
        double targetX = mc.thePlayer.posX;
        double targetY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight() * 0.5D;
        double targetZ = mc.thePlayer.posZ;
        for (Object object : mc.theWorld.loadedEntityList) {
            if (!(object instanceof EntityFireball)) continue;
            EntityFireball candidate = (EntityFireball) object;
            if (candidate.isDead || candidate.shootingEntity == mc.thePlayer) continue;
            double distance = mc.thePlayer.getDistanceToEntity(candidate);
            if (distance > range.getValue() || distance >= bestDistance
                    || !mc.thePlayer.canEntityBeSeen(candidate)
                    || !isIncomingPath(candidate, targetX, targetY, targetZ)) continue;
            best = candidate;
            bestDistance = distance;
        }

        if (best == null) return;
        mc.playerController.attackEntity(mc.thePlayer, best);
        mc.thePlayer.swingItem();
        cooldown = cooldownTicksForDelay(delay.getValue());
    }

    static int cooldownTicksForDelay(double configuredDelay) {
        return Math.max(0, (int) Math.round(configuredDelay));
    }

    private boolean isIncomingPath(EntityFireball fireball, double targetX,
                                   double targetY, double targetZ) {
        double dx = targetX - fireball.posX;
        double dy = targetY - fireball.posY;
        double dz = targetZ - fireball.posZ;
        double mx = fireball.motionX;
        double my = fireball.motionY;
        double mz = fireball.motionZ;
        double speedSquared = mx * mx + my * my + mz * mz;
        if (speedSquared < 1.0E-6D) return false;

        // Project the player onto the fireball's forward motion ray. A positive
        // projection means the projectile is moving toward, not away from, us.
        double projection = (dx * mx + dy * my + dz * mz) / speedSquared;
        if (projection <= 0.0D || projection > predictionTicks.getValue()) return false;

        double closestX = dx - mx * projection;
        double closestY = dy - my * projection;
        double closestZ = dz - mz * projection;
        double tolerance = pathTolerance.getValue();
        return closestX * closestX + closestY * closestY + closestZ * closestZ
                <= tolerance * tolerance;
    }
}
