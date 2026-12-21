package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DebugModule extends ClientModule {
    private final BooleanSetting showFps = addSetting(
            new BooleanSetting("Show FPS", true));
    private final BooleanSetting showPing = addSetting(
            new BooleanSetting("Show ping", true));
    private final BooleanSetting showSpeed = addSetting(
            new BooleanSetting("Show movement speed", true));

    public DebugModule(ModuleSource source) {
        super("Debug", "Displays live client and player diagnostics.",
                ModuleCategory.MISC, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        StringBuilder line = new StringBuilder("Debug");
        if (showFps.getValue()) {
            line.append(" | FPS ").append(Minecraft.getDebugFPS());
        }
        if (showPing.getValue()) {
            int ping = -1;
            if (mc.getNetHandler() != null) {
                NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                if (info != null) ping = info.getResponseTime();
            }
            line.append(" | Ping ").append(ping < 0 ? "N/A" : ping + "ms");
        }
        if (showSpeed.getValue()) {
            double speed = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX
                    + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
            line.append(" | Speed ")
                    .append(String.format(java.util.Locale.US, "%.3f", speed));
        }
        if (line.length() == 5) return;
        mc.fontRendererObj.drawStringWithShadow(line.toString(), 4,
                event.resolution.getScaledHeight() - 24, 0xFFAAAAAA);
    }
}
