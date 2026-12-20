package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public final class NoFallModule extends ClientModule {
    private final NumberSetting minimumFall = addSetting(
            new NumberSetting("Minimum fall distance", 3.0, 1.0, 10.0, 0.5));
    private final NumberSetting groundDistance = addSetting(
            new NumberSetting("Ground distance", 0.35, 0.05, 1.0, 0.05));

    public NoFallModule(ModuleSource source) {
        super("No Fall", "Sends an on-ground packet shortly before landing.",
                ModuleCategory.PLAYER, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.getNetHandler() == null
                || mc.thePlayer.onGround || mc.thePlayer.motionY >= 0.0D
                || mc.thePlayer.isInWater() || mc.thePlayer.isInLava()
                || mc.thePlayer.isRiding()
                || mc.thePlayer.fallDistance < minimumFall.getValue()) return;
        double feetY = mc.thePlayer.getEntityBoundingBox().minY;
        Vec3 start = new Vec3(mc.thePlayer.posX, feetY, mc.thePlayer.posZ);
        Vec3 end = new Vec3(mc.thePlayer.posX, feetY - 2.0D, mc.thePlayer.posZ);
        MovingObjectPosition hit = mc.theWorld.rayTraceBlocks(start, end, false, true, false);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        double distance = start.distanceTo(hit.hitVec);
        if (distance <= groundDistance.getValue()) {
            mc.getNetHandler().addToSendQueue(new C03PacketPlayer(true));
            mc.thePlayer.fallDistance = 0.0F;
        }
    }
}
