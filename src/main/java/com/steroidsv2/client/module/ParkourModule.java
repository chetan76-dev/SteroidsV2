package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

public final class ParkourModule extends ClientModule {
    public ParkourModule(ModuleSource source) {
        super("Parkour", "Automatically jumps when moving toward a ledge.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.onGround && mc.gameSettings.keyBindForward.isKeyDown()
                && !mc.thePlayer.isSneaking() && !mc.thePlayer.isCollidedHorizontally) {
            double aheadX = mc.thePlayer.posX - Math.sin(Math.toRadians(mc.thePlayer.rotationYaw)) * 0.35D;
            double aheadZ = mc.thePlayer.posZ + Math.cos(Math.toRadians(mc.thePlayer.rotationYaw)) * 0.35D;
            net.minecraft.util.BlockPos below = new net.minecraft.util.BlockPos(
                    aheadX, mc.thePlayer.getEntityBoundingBox().minY - 0.5D, aheadZ);
            if (mc.theWorld.isAirBlock(below)) mc.thePlayer.jump();
        }
    }
}
