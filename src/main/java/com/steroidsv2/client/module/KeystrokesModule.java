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

    @Override public void onEnable() { registerEventListener(this); }
    @Override public void onDisable() { unregisterEventListener(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        java.util.List<KeystrokesLayout.Rect> keys = KeystrokesLayout.keys(
                event.resolution.getScaledWidth(), event.resolution.getScaledHeight(), scale.getValue());
        String[] labels = {"W", "A", "S", "D", "SPACE"};
        boolean[] pressed = {
                mc.gameSettings.keyBindForward.isKeyDown(),
                mc.gameSettings.keyBindLeft.isKeyDown(),
                mc.gameSettings.keyBindBack.isKeyDown(),
                mc.gameSettings.keyBindRight.isKeyDown(),
                mc.gameSettings.keyBindJump.isKeyDown()
        };
        for (int i = 0; i < keys.size(); i++) {
            KeystrokesLayout.Rect key = keys.get(i);
            drawKey(mc, key.x, key.y, key.width, key.height, labels[i], pressed[i]);
        }
    }

    private void drawKey(Minecraft mc, int x, int y, int width, int height,
                         String label, boolean active) {
        Gui.drawRect(x, y, x + width, y + height, active ? 0xFFE34242 : 0xAA15151B);
        int textWidth = mc.fontRendererObj.getStringWidth(label);
        mc.fontRendererObj.drawStringWithShadow(label,
                x + (width - textWidth) / 2, y + (height - 8) / 2, 0xFFFFFFFF);
    }
}
