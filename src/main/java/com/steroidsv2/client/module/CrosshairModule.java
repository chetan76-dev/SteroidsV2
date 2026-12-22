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

    @Override public void onEnable() { registerEventListener(this); }
    @Override public void onDisable() { unregisterEventListener(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        event.setCanceled(true);
        Minecraft mc = Minecraft.getMinecraft();
        int cx = event.resolution.getScaledWidth() / 2;
        int cy = event.resolution.getScaledHeight() / 2;
        int rgb = "White".equals(color.getValue()) ? 0xFFFFFFFF
                : "Green".equals(color.getValue()) ? 0xFF55FF55 : 0xFFFF5555;
        for (CrosshairGeometry.Rect arm : CrosshairGeometry.armsWithin(cx, cy,
                size.getValue().intValue(), gap.getValue().intValue(),
                thickness.getValue().intValue(),
                event.resolution.getScaledWidth(), event.resolution.getScaledHeight())) {
            Gui.drawRect(arm.left, arm.top, arm.right, arm.bottom, rgb);
        }
    }
}
