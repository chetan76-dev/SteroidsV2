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
                    || TargetFilters.isFriend(candidate.getName())) continue;
            if (TargetFilters.ignoreInvisible && candidate.isInvisible()) continue;
            if (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(candidate)) continue;
            if (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(candidate.getUniqueID()) == null)) continue;
            double distance = mc.thePlayer.getDistanceToEntity(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                target = candidate;
            }
        }
        if (target == null) return;

        double dx = target.posX - mc.thePlayer.posX + target.motionX * bestDistance / velocity;
        double dz = target.posZ - mc.thePlayer.posZ + target.motionZ * bestDistance / velocity;
        double dy = target.posY + target.getEyeHeight() * 0.8D
                - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double gravity = 0.05D;
        double v2 = velocity * velocity;
        double discriminant = v2 * v2 - gravity * (gravity * horizontal * horizontal + 2.0D * dy * v2);
        if (discriminant < 0.0D || horizontal < 0.001D) return;
        double angle = Math.atan((v2 - Math.sqrt(discriminant)) / (gravity * horizontal));
        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float targetPitch = (float) (-angle * 180.0D / Math.PI);
        float factor = (float) (smooth.getValue() / 100.0D * 0.6D);
        mc.thePlayer.rotationYaw += MathHelper.wrapAngleTo180_float(
                targetYaw - mc.thePlayer.rotationYaw) * factor;
        mc.thePlayer.rotationPitch += (targetPitch - mc.thePlayer.rotationPitch) * factor;
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch, -90.0F, 90.0F);
    }
}
