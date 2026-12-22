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

    @Override public void onEnable() { registerEventListener(this); }
    @Override public void onDisable() { unregisterEventListener(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        java.util.List<CoordinatesText.Line> lines = CoordinatesText.build(
                mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ,
                mc.thePlayer.dimension, mc.thePlayer.getHorizontalFacing().getName(),
                showFacing.getValue(), showDimension.getValue(), showPortalCoords.getValue());
        int screenWidth = event.resolution.getScaledWidth();
        int screenHeight = event.resolution.getScaledHeight();
        int visibleLines = CoordinatesLayout.visibleLineCount(
                lines.size(), screenHeight, mc.fontRendererObj.FONT_HEIGHT);
        int maxTextWidth = CoordinatesLayout.maximumTextWidth(screenWidth);
        int y = 4;
        for (int i = 0; i < visibleLines; i++) {
            CoordinatesText.Line line = lines.get(i);
            String text = mc.fontRendererObj.trimStringToWidth(line.text, maxTextWidth);
            mc.fontRendererObj.drawStringWithShadow(text, 4, y, line.color);
            y += mc.fontRendererObj.FONT_HEIGHT + 2;
        }
    }
}
