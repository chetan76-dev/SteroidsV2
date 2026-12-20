package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DebugModule extends ClientModule {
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
        int ping = -1;
        if (mc.getNetHandler() != null) {
            NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            if (info != null) ping = info.getResponseTime();
        }
        double speed = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX
                + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
        String line = "Debug | FPS " + Minecraft.getDebugFPS()
                + " | Ping " + ping + "ms | Speed " + String.format(java.util.Locale.US, "%.3f", speed);
        mc.fontRendererObj.drawStringWithShadow(line, 4,
                event.resolution.getScaledHeight() - 24, 0xFFAAAAAA);
    }
}
