package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.BlockPos;

public final class SafeWalkModule extends ClientModule {
    private final NumberSetting edgeDistance = addSetting(
            new NumberSetting("Edge distance", 0.35, 0.1, 0.8, 0.05));
    private boolean forcedSneak;
    private EntityPlayerSP trackedPlayer;

    public SafeWalkModule(ModuleSource source) {
        this("Safe Walk", source);
    }

    public SafeWalkModule(String name, ModuleSource source) {
        this(name, ModuleCategory.MOVEMENT, source);
    }

    public SafeWalkModule(String name, ModuleCategory category, ModuleSource source) {
        super(name, "Automatically sneaks near unsupported edges.", category, source);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        restoreForcedSneak(mc);
        trackedPlayer = null;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            restoreForcedSneak(mc);
            trackedPlayer = null;
            return;
        }
        if (trackedPlayer != mc.thePlayer) {
            restoreForcedSneak(mc);
            trackedPlayer = mc.thePlayer;
        }
        if (mc.currentScreen != null) { releaseIfNeeded(mc); return; }
        if (!mc.thePlayer.onGround || mc.thePlayer.isRiding()
                || (!mc.gameSettings.keyBindForward.isKeyDown()
                && !mc.gameSettings.keyBindBack.isKeyDown()
                && !mc.gameSettings.keyBindLeft.isKeyDown()
                && !mc.gameSettings.keyBindRight.isKeyDown())) {
            releaseIfNeeded(mc);
            return;
        }
        double yaw = Math.toRadians(mc.thePlayer.rotationYaw);
        double forward = (mc.gameSettings.keyBindForward.isKeyDown() ? 1.0D : 0.0D)
                - (mc.gameSettings.keyBindBack.isKeyDown() ? 1.0D : 0.0D);
        double strafe = (mc.gameSettings.keyBindLeft.isKeyDown() ? 1.0D : 0.0D)
                - (mc.gameSettings.keyBindRight.isKeyDown() ? 1.0D : 0.0D);
        double dx = -Math.sin(yaw) * forward + Math.cos(yaw) * strafe;
        double dz = Math.cos(yaw) * forward + Math.sin(yaw) * strafe;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 0.0D) { dx /= length; dz /= length; }
        double distance = edgeDistance.getValue();
        BlockPos support = new BlockPos(mc.thePlayer.posX + dx * distance,
                mc.thePlayer.getEntityBoundingBox().minY - 0.1D,
                mc.thePlayer.posZ + dz * distance);
        boolean edge = mc.theWorld.isAirBlock(support);
        if (edge) {
            mc.thePlayer.setSneaking(true);
            forcedSneak = true;
        } else {
            releaseIfNeeded(mc);
        }
    }

    private void releaseIfNeeded(Minecraft mc) {
        if (forcedSneak && !mc.gameSettings.keyBindSneak.isKeyDown()
                && trackedPlayer != null) trackedPlayer.setSneaking(false);
        forcedSneak = false;
    }

    private void restoreForcedSneak(Minecraft mc) {
        if (forcedSneak && trackedPlayer != null && mc.gameSettings != null
                && !mc.gameSettings.keyBindSneak.isKeyDown()) {
            trackedPlayer.setSneaking(false);
        }
        forcedSneak = false;
    }
}
