package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class KeystrokesModule extends ClientModule {
    private final NumberSetting scale = addSetting(
            new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.1));

    public KeystrokesModule(ModuleSource source) {
        super("Keystrokes", "Displays live WASD and jump key indicators.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        int unit = Math.max(16, (int) (24.0D * scale.getValue()));
        int gap = 3;
        int x = 10;
        int y = event.resolution.getScaledHeight() - unit * 3 - gap * 2 - 12;
        drawKey(mc, x + unit + gap, y, unit, "W", mc.gameSettings.keyBindForward.isKeyDown());
        drawKey(mc, x, y + unit + gap, unit, "A", mc.gameSettings.keyBindLeft.isKeyDown());
        drawKey(mc, x + unit + gap, y + unit + gap, unit, "S", mc.gameSettings.keyBindBack.isKeyDown());
        drawKey(mc, x + (unit + gap) * 2, y + unit + gap, unit, "D", mc.gameSettings.keyBindRight.isKeyDown());
        drawKey(mc, x, y + (unit + gap) * 2, unit * 3 + gap * 2, "SPACE",
                mc.gameSettings.keyBindJump.isKeyDown());
    }

    private void drawKey(Minecraft mc, int x, int y, int width, String label, boolean active) {
        int height = Math.max(14, (int) (24.0D * scale.getValue()));
        Gui.drawRect(x, y, x + width, y + height, active ? 0xFFE34242 : 0xAA15151B);
        int textWidth = mc.fontRendererObj.getStringWidth(label);
        mc.fontRendererObj.drawStringWithShadow(label,
                x + (width - textWidth) / 2, y + (height - 8) / 2, 0xFFFFFFFF);
    }
}
