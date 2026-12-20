package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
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

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (requireClick.getValue() && !mc.gameSettings.keyBindAttack.isKeyDown()) return;
        if (diggingCheck.getValue() && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) return;

        EntityPlayer target = null;
        double best = range.getValue();
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer candidate = (EntityPlayer) object;
            if (candidate == mc.thePlayer || candidate.isDead || candidate.getHealth() <= 0.0F
                    || candidate.isInvisible() || TargetFilters.isFriend(candidate.getName())) continue;
            if (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(candidate)) continue;
            if (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(candidate.getUniqueID()) == null)) continue;
            if (!throughWalls.getValue() && !mc.thePlayer.canEntityBeSeen(candidate)) continue;
            double distance = mc.thePlayer.getDistanceToEntity(candidate);
            if (distance < best) { best = distance; target = candidate; }
        }
        if (target == null) return;

        double dx = target.posX - mc.thePlayer.posX;
        double dz = target.posZ - mc.thePlayer.posZ;
        double dy = target.posY + target.getEyeHeight() * 0.85D
                - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float desiredYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float desiredPitch = (float) (-Math.atan2(dy, horizontal) * 180.0D / Math.PI);
        float yawDelta = MathHelper.wrapAngleTo180_float(desiredYaw - mc.thePlayer.rotationYaw);
        float pitchDelta = desiredPitch - mc.thePlayer.rotationPitch;
        if (Math.abs(yawDelta) > yawFov.getValue()
                || Math.abs(pitchDelta) > pitchFov.getValue()) return;
        mc.thePlayer.rotationYaw += yawDelta * yawStrength.getValue().floatValue();
        mc.thePlayer.rotationPitch += pitchDelta * pitchStrength.getValue().floatValue();
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch, -90.0F, 90.0F);
    }
}
