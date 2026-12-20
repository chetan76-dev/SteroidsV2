package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ModOverlayModule extends ClientModule {
    public ModOverlayModule(ModuleSource source) {
        super("Mod Overlay", "Displays the SteroidsV2 client watermark.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        mc.fontRendererObj.drawStringWithShadow("SteroidsV2",
                4, event.resolution.getScaledHeight() - 12, 0xFFFF5555);
    }
}
