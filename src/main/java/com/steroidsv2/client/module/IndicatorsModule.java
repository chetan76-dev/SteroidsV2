package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class IndicatorsModule extends ClientModule {
    public IndicatorsModule(ModuleSource source) {
        super("Indicators", "Displays a compact health and armor indicator.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        int x = 6;
        int y = event.resolution.getScaledHeight() - 34;
        float health = Math.max(0.0F, mc.thePlayer.getHealth());
        float maxHealth = Math.max(1.0F, mc.thePlayer.getMaxHealth());
        int barWidth = 100;
        int filled = Math.max(0, Math.min(barWidth, (int) (barWidth * health / maxHealth)));
        Gui.drawRect(x, y, x + barWidth, y + 5, 0xAA222222);
        Gui.drawRect(x, y, x + filled, y + 5, health <= 6.0F ? 0xFFFF4444 : 0xFF55CC77);
        mc.fontRendererObj.drawStringWithShadow("HP " + String.format(java.util.Locale.US, "%.1f", health)
                + "  Armor " + mc.thePlayer.getTotalArmorValue(), x, y - 10, 0xFFFFFFFF);
    }
}
