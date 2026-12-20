package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public final class CrosshairModule extends ClientModule {
    private final NumberSetting length = addSetting(new NumberSetting("Length", 4.0, 1.0, 12.0, 1.0));
    private final NumberSetting gap = addSetting(new NumberSetting("Gap", 3.0, 0.0, 10.0, 1.0));
    private final NumberSetting thickness = addSetting(new NumberSetting("Thickness", 1.0, 1.0, 4.0, 1.0));

    public CrosshairModule(ModuleSource source) {
        super("Crosshair", "Replaces the vanilla crosshair with a configurable one.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        event.setCanceled(true);
        int cx = event.resolution.getScaledWidth() / 2;
        int cy = event.resolution.getScaledHeight() / 2;
        int arm = length.getValue().intValue();
        int space = gap.getValue().intValue();
        int thick = thickness.getValue().intValue();
        int half = thick / 2;
        Gui.drawRect(cx - half, cy - space - arm, cx - half + thick, cy - space, 0xFFFFFFFF);
        Gui.drawRect(cx - half, cy + space + 1, cx - half + thick, cy + space + arm + 1, 0xFFFFFFFF);
        Gui.drawRect(cx - space - arm, cy - half, cx - space, cy - half + thick, 0xFFFFFFFF);
        Gui.drawRect(cx + space + 1, cy - half, cx + space + arm + 1, cy - half + thick, 0xFFFFFFFF);
    }
}
