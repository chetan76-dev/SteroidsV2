package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public final class PingModule extends ClientModule {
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
        String text = "Ping: " + Math.max(0, info.getResponseTime()) + " ms";
        mc.fontRendererObj.drawStringWithShadow(text, 4, 16, 0xFFFFFF);
    }
}
