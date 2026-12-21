package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.util.MathHelper;

public final class BowAimbotModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 30.0, 5.0, 60.0, 1.0));
    private final NumberSetting smooth = addSetting(
            new NumberSetting("Smoothness", 35.0, 1.0, 100.0, 1.0));
    private final NumberSetting fov = addSetting(
            new NumberSetting("FOV", 120.0, 10.0, 360.0, 5.0));

    public BowAimbotModule(ModuleSource source) {
        super("Bow Aimbot", "Aims toward nearby players while drawing a bow.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || !mc.thePlayer.isUsingItem() || mc.thePlayer.getItemInUse() == null
                || !(mc.thePlayer.getItemInUse().getItem() instanceof ItemBow)) return;

        // 1.8.9 getItemInUseCount() is the remaining use duration (starts
        // near 72,000), not elapsed draw ticks. Convert before calculating charge.
        int drawTicks = Math.max(0, 72000 - mc.thePlayer.getItemInUseCount());
        float charge = drawTicks / 20.0F;
        charge = (charge * charge + 2.0F * charge) / 3.0F;
        if (charge < 0.1F) return;
        charge = Math.min(1.0F, charge);
        double velocity = 3.0D * charge;
        EntityPlayer target = null;
        double bestDistance = range.getValue();
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer candidate = (EntityPlayer) object;
            if (candidate == mc.thePlayer || candidate.isDead || candidate.getHealth() <= 0.0F
                    || TargetFilters.isFriend(candidate.getName())
                    || TargetFilters.isTeammate(candidate)
                    || TargetFilters.isBot(candidate)
                    || (TargetFilters.ignoreInvisible && candidate.isInvisible())
                    || !mc.thePlayer.canEntityBeSeen(candidate)) continue;
            double distance = mc.thePlayer.getDistanceToEntity(candidate);
            if (distance >= bestDistance) continue;
            double aimX = candidate.posX - mc.thePlayer.posX;
            double aimZ = candidate.posZ - mc.thePlayer.posZ;
            float candidateYaw = (float) (Math.atan2(aimZ, aimX) * 180.0D / Math.PI) - 90.0F;
            float yawDifference = Math.abs(MathHelper.wrapAngleTo180_float(
                    candidateYaw - mc.thePlayer.rotationYaw));
            if (yawDifference > fov.getValue() * 0.5D) continue;
            bestDistance = distance;
            target = candidate;
        }
        if (target == null) return;

        double dx = target.posX - mc.thePlayer.posX;
        double dz = target.posZ - mc.thePlayer.posZ;
        double dy = target.posY + target.getEyeHeight() * 0.8D
                - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 0.001D || velocity <= 0.001D) return;

        // Estimate flight time, then account for the target's vertical movement.
        // Re-solve the ballistic arc once using the adjusted target height.
        double gravity = 0.05D;
        double v2 = velocity * velocity;
        double initialDiscriminant = v2 * v2
                - gravity * (gravity * horizontal * horizontal + 2.0D * dy * v2);
        if (initialDiscriminant < 0.0D) return;
        double initialAngle = Math.atan((v2 - Math.sqrt(initialDiscriminant))
                / (gravity * horizontal));
        double horizontalSpeed = velocity * Math.cos(initialAngle);
        if (horizontalSpeed <= 0.001D) return;
        double flightTicks = horizontal / horizontalSpeed;

        // Predict all three target axes using the estimated flight duration.
        dx += target.motionX * flightTicks;
        dz += target.motionZ * flightTicks;
        dy += target.motionY * flightTicks;
        horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 0.001D) return;

        double discriminant = v2 * v2
                - gravity * (gravity * horizontal * horizontal + 2.0D * dy * v2);
        if (discriminant < 0.0D) return;
        double angle = Math.atan((v2 - Math.sqrt(discriminant))
                / (gravity * horizontal));
        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float targetPitch = (float) (-angle * 180.0D / Math.PI);
        float factor = (float) (smooth.getValue() / 100.0D * 0.6D);
        mc.thePlayer.rotationYaw += MathHelper.wrapAngleTo180_float(
                targetYaw - mc.thePlayer.rotationYaw) * factor;
        mc.thePlayer.rotationPitch += (targetPitch - mc.thePlayer.rotationPitch) * factor;
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch, -90.0F, 90.0F);
    }
}
