package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public final class AimAssistModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1));
    private final NumberSetting fov = addSetting(
            new NumberSetting("FOV", 90.0, 10.0, 180.0, 5.0));
    private final NumberSetting pitchFov = addSetting(
            new NumberSetting("Pitch FOV", 60.0, 5.0, 180.0, 5.0));
    private final NumberSetting speed = addSetting(
            new NumberSetting("Speed", 35.0, 1.0, 100.0, 1.0));
    private final ModeSetting targetPriority = addSetting(
            new ModeSetting("Target priority", "Angle", "Angle", "Distance"));
    private final ModeSetting aimPoint = addSetting(
            new ModeSetting("Aim point", "Head", "Head", "Chest"));
    private final BooleanSetting requireAttack = addSetting(
            new BooleanSetting("Require Left Click", true));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    public AimAssistModule(ModuleSource source) {
        super("Aim Assist", "Smoothly assists aim toward nearby players.",
                ModuleCategory.COMBAT, source);
    }

    private double getAimHeight(EntityPlayer target) {
        double heightFactor = "Chest".equals(aimPoint.getValue()) ? 0.55D : 0.90D;
        return target.getEyeHeight() * heightFactor;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;
        if (player == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (requireAttack.getValue() && !mc.gameSettings.keyBindAttack.isKeyDown()) return;

        EntityPlayer target = null;
        double bestAngle = Double.MAX_VALUE;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer candidate = (EntityPlayer) object;
            if (candidate == player || candidate.isDead || candidate.getHealth() <= 0.0F) continue;
            if (TargetFilters.isFriend(candidate.getName())
                    || TargetFilters.isTeammate(candidate)
                    || TargetFilters.isBot(candidate)
                    || (TargetFilters.ignoreInvisible && candidate.isInvisible())) continue;
            if (visibleOnly.getValue() && !player.canEntityBeSeen(candidate)) continue;
            double distance = player.getDistanceToEntity(candidate);
            if (distance > range.getValue()) continue;

            double dx = candidate.posX - player.posX;
            double dz = candidate.posZ - player.posZ;
            double dy = candidate.posY + getAimHeight(candidate)
                    - (player.posY + player.getEyeHeight());
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            float targetPitch = (float) (-Math.atan2(dy, horizontal) * 180.0 / Math.PI);
            float yawDiff = MathHelper.wrapAngleTo180_float(targetYaw - player.rotationYaw);
            float pitchDiff = targetPitch - player.rotationPitch;
            double angle = Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
            if (Math.abs(yawDiff) > fov.getValue() * 0.5
                    || Math.abs(pitchDiff) > pitchFov.getValue() * 0.5) continue;
            double priority = "Distance".equals(targetPriority.getValue())
                    ? distance : angle;
            if (priority >= bestAngle) continue;
            bestAngle = priority;
            target = candidate;
        }

        if (target == null) return;
        double dx = target.posX - player.posX;
        double dz = target.posZ - player.posZ;
        double dy = target.posY + getAimHeight(target)
                - (player.posY + player.getEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) (-Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        float factor = (float) (speed.getValue() / 100.0 * 0.65);
        player.rotationYaw += MathHelper.wrapAngleTo180_float(yaw - player.rotationYaw) * factor;
        player.rotationPitch += (pitch - player.rotationPitch) * factor;
        player.rotationPitch = MathHelper.clamp_float(player.rotationPitch, -90.0F, 90.0F);
    }
}