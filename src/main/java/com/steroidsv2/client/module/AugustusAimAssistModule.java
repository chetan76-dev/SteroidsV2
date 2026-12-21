package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;

public final class AugustusAimAssistModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Pre aim range", 5.0, 1.0, 8.0, 0.25));
    private final NumberSetting yawFov = addSetting(
            new NumberSetting("Yaw FOV", 45.0, 5.0, 180.0, 1.0));
    private final NumberSetting pitchFov = addSetting(
            new NumberSetting("Pitch FOV", 26.0, 5.0, 90.0, 1.0));
    private final NumberSetting yawStrength = addSetting(
            new NumberSetting("Yaw strength", 0.5, 0.0, 1.0, 0.05));
    private final NumberSetting pitchStrength = addSetting(
            new NumberSetting("Pitch strength", 0.5, 0.0, 1.0, 0.05));
    private final ModeSetting aimPoint = addSetting(
            new ModeSetting("Aim point", "Head", "Head", "Chest"));
    private final BooleanSetting requireClick = addSetting(
            new BooleanSetting("Require attack click", true));
    private final BooleanSetting diggingCheck = addSetting(
            new BooleanSetting("Disable while digging", true));
    private final BooleanSetting throughWalls = addSetting(
            new BooleanSetting("Select through walls", false));

    public AugustusAimAssistModule(ModuleSource source) {
        super("Aim Assist", "Augustus-style smooth mouse aim assistance.",
                ModuleCategory.COMBAT, source);
    }

    private double getAimHeight(EntityPlayer target) {
        double heightFactor = "Chest".equals(aimPoint.getValue()) ? 0.55D : 0.90D;
        return target.getEyeHeight() * heightFactor;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (requireClick.getValue() && !mc.gameSettings.keyBindAttack.isKeyDown()) return;
        if (diggingCheck.getValue() && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) return;

        EntityPlayer target = null;
        double bestAngle = Double.MAX_VALUE;
        float selectedYawDelta = 0.0F;
        float selectedPitchDelta = 0.0F;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer candidate = (EntityPlayer) object;
            if (candidate == mc.thePlayer || candidate.isDead || candidate.getHealth() <= 0.0F
                    || TargetFilters.isFriend(candidate.getName())
                    || TargetFilters.isTeammate(candidate)
                    || TargetFilters.isBot(candidate)
                    || (TargetFilters.ignoreInvisible && candidate.isInvisible())) continue;
            if (!throughWalls.getValue() && !mc.thePlayer.canEntityBeSeen(candidate)) continue;
            if (mc.thePlayer.getDistanceToEntity(candidate) > range.getValue()) continue;

            double dx = candidate.posX - mc.thePlayer.posX;
            double dz = candidate.posZ - mc.thePlayer.posZ;
            double dy = candidate.posY + getAimHeight(candidate)
                    - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float desiredYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
            float desiredPitch = (float) (-Math.atan2(dy, horizontal) * 180.0D / Math.PI);
            float yawDelta = MathHelper.wrapAngleTo180_float(
                    desiredYaw - mc.thePlayer.rotationYaw);
            float pitchDelta = desiredPitch - mc.thePlayer.rotationPitch;
            if (Math.abs(yawDelta) > yawFov.getValue() * 0.5
                    || Math.abs(pitchDelta) > pitchFov.getValue() * 0.5) continue;
            double angle = Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
            if (angle >= bestAngle) continue;
            bestAngle = angle;
            target = candidate;
            selectedYawDelta = yawDelta;
            selectedPitchDelta = pitchDelta;
        }
        if (target == null) return;
        float yawDelta = selectedYawDelta;
        float pitchDelta = selectedPitchDelta;
        mc.thePlayer.rotationYaw += yawDelta * yawStrength.getValue().floatValue();
        mc.thePlayer.rotationPitch += pitchDelta * pitchStrength.getValue().floatValue();
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch, -90.0F, 90.0F);
    }
}
