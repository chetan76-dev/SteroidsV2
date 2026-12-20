package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public final class KeystrokesModule extends ClientModule {
    public KeystrokesModule(ModuleSource source) {
        super("Keystrokes", "Displays movement and mouse-button input.",
                ModuleCategory.RENDER, source);
    }
    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        int x = 6, y = event.resolution.getScaledHeight() - 76;
        drawKey(mc, "W", x + 22, y, mc.gameSettings.keyBindForward.isKeyDown());
        drawKey(mc, "A", x, y + 22, mc.gameSettings.keyBindLeft.isKeyDown());
        drawKey(mc, "S", x + 22, y + 22, mc.gameSettings.keyBindBack.isKeyDown());
        drawKey(mc, "D", x + 44, y + 22, mc.gameSettings.keyBindRight.isKeyDown());
        drawKey(mc, "LMB", x, y + 44, org.lwjgl.input.Mouse.isButtonDown(0));
        drawKey(mc, "RMB", x + 44, y + 44, org.lwjgl.input.Mouse.isButtonDown(1));
    }

    private void drawKey(Minecraft mc, String label, int x, int y, boolean down) {
        Gui.drawRect(x, y, x + 20, y + 19, down ? 0xCCAA3333 : 0xAA111111);
        int width = mc.fontRendererObj.getStringWidth(label);
        mc.fontRendererObj.drawStringWithShadow(label, x + (20 - width) / 2, y + 6, 0xFFFFFF);
    }
}
