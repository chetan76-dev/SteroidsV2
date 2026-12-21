package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public final class CoordinatesModule extends ClientModule {
    private final BooleanSetting showFacing = addSetting(
            new BooleanSetting("Show facing direction", true));
    private final BooleanSetting showDimension = addSetting(
            new BooleanSetting("Show dimension", true));
    private final BooleanSetting showPortalCoords = addSetting(
            new BooleanSetting("Show portal coordinates", true));

    public CoordinatesModule(ModuleSource source) {
        super("Coordinates", "Displays your current world coordinates.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        int x = (int) Math.floor(mc.thePlayer.posX);
        int y = (int) Math.floor(mc.thePlayer.posY);
        int z = (int) Math.floor(mc.thePlayer.posZ);
        StringBuilder text = new StringBuilder("XYZ: ")
                .append(x).append(" / ").append(y).append(" / ").append(z);
        if (showFacing.getValue()) {
            text.append("  ").append(mc.thePlayer.getHorizontalFacing().getName().toUpperCase(java.util.Locale.US));
        }
        if (showDimension.getValue()) {
            int dimension = mc.thePlayer.dimension;
            String dimensionName = dimension == 0 ? "Overworld"
                    : dimension == -1 ? "Nether"
                    : dimension == 1 ? "The End" : "Dimension " + dimension;
            text.append("  |  ").append(dimensionName);
        }
        if (showPortalCoords.getValue()) {
            int dimension = mc.thePlayer.dimension;
            if (dimension == 0) {
                text.append("  |  Nether: ")
                        .append((int) Math.floor(mc.thePlayer.posX / 8.0D))
                        .append(" / ").append((int) Math.floor(mc.thePlayer.posZ / 8.0D));
            } else if (dimension == -1) {
                text.append("  |  Overworld: ")
                        .append((int) Math.floor(mc.thePlayer.posX * 8.0D))
                        .append(" / ").append((int) Math.floor(mc.thePlayer.posZ * 8.0D));
            }
        }
        mc.fontRendererObj.drawStringWithShadow(text.toString(),
                4, 4, 0xFFFFFF);
    }
}
