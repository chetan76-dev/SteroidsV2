package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public final class PingModule extends ClientModule {
    private final BooleanSetting showLabel = addSetting(
            new BooleanSetting("Show Ping label", true));
    private final BooleanSetting showUnit = addSetting(
            new BooleanSetting("Show ms unit", true));
    private final BooleanSetting showWarningMarker = addSetting(
            new BooleanSetting("Show warning marker", true));
    private final NumberSetting warningThreshold = addSetting(
            new NumberSetting("Warning ping (ms)", 150.0, 50.0, 500.0, 10.0));
    private final NumberSetting xOffset = addSetting(
            new NumberSetting("X position", 4.0, 0.0, 500.0, 1.0));
    private final NumberSetting yOffset = addSetting(
            new NumberSetting("Y position", 16.0, 0.0, 500.0, 1.0));

    public PingModule(ModuleSource source) {
        super("Ping", "Displays your current server latency.",
                ModuleCategory.RENDER, source);
    }
    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.getNetHandler() == null) return;
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        if (info == null) return;
        int ping = Math.max(0, info.getResponseTime());
        boolean warning = ping >= warningThreshold.getValue();
        String text = (showLabel.getValue() ? "Ping: " : "")
                + ping + (showUnit.getValue() ? " ms" : "")
                + (warning && showWarningMarker.getValue() ? " !" : "");
        int color = warning ? 0xFFFF5555
                : ping >= warningThreshold.getValue() * 0.6D ? 0xFFFFCC55 : 0xFF55FF55;
        int x = Math.min(xOffset.getValue().intValue(),
                Math.max(0, event.resolution.getScaledWidth() - mc.fontRendererObj.getStringWidth(text)));
        int y = Math.min(yOffset.getValue().intValue(),
                Math.max(0, event.resolution.getScaledHeight() - mc.fontRendererObj.FONT_HEIGHT));
        mc.fontRendererObj.drawStringWithShadow(text, x, y, color);
    }
}
