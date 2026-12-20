package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class CrosshairModule extends ClientModule {
    private final NumberSetting size = addSetting(
            new NumberSetting("Size", 5.0, 2.0, 16.0, 1.0));
    private final NumberSetting gap = addSetting(
            new NumberSetting("Gap", 3.0, 0.0, 10.0, 1.0));
    private final NumberSetting thickness = addSetting(
            new NumberSetting("Thickness", 1.0, 1.0, 4.0, 1.0));
    private final ModeSetting color = addSetting(
            new ModeSetting("Color", "Red", "Red", "White", "Green"));

    public CrosshairModule(ModuleSource source) {
        super("Crosshair", "Replaces the vanilla crosshair with a configurable cross.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        event.setCanceled(true);
        Minecraft mc = Minecraft.getMinecraft();
        int cx = event.resolution.getScaledWidth() / 2;
        int cy = event.resolution.getScaledHeight() / 2;
        int s = size.getValue().intValue();
        int g = gap.getValue().intValue();
        int t = thickness.getValue().intValue();
        int rgb = "White".equals(color.getValue()) ? 0xFFFFFFFF
                : "Green".equals(color.getValue()) ? 0xFF55FF55 : 0xFFFF5555;
        Gui.drawRect(cx - g - s, cy - t / 2, cx - g, cy - t / 2 + t, rgb);
        Gui.drawRect(cx + g, cy - t / 2, cx + g + s, cy - t / 2 + t, rgb);
        Gui.drawRect(cx - t / 2, cy - g - s, cx - t / 2 + t, cy - g, rgb);
        Gui.drawRect(cx - t / 2, cy + g, cx - t / 2 + t, cy + g + s, rgb);
    }
}
