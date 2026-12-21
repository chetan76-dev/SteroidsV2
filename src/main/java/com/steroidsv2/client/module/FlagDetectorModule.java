package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Reports server position corrections without modifying or cancelling them. */
public final class FlagDetectorModule extends ClientModule {
    private final BooleanSetting showCount = addSetting(
            new BooleanSetting("Show correction count", true));
    private final BooleanSetting showElapsed = addSetting(
            new BooleanSetting("Show time since correction", true));
    private final NumberSetting displayTime = addSetting(
            new NumberSetting("Display time (seconds)", 5.0, 1.0, 30.0, 1.0));
    private final NumberSetting xOffset = addSetting(
            new NumberSetting("X position", 4.0, 0.0, 500.0, 1.0));
    private final NumberSetting yOffset = addSetting(
            new NumberSetting("Y position", 32.0, 0.0, 500.0, 1.0));
    private volatile int correctionCount;
    private volatile long lastCorrectionAt;
    private volatile String lastCorrection = "No corrections detected";

    public FlagDetectorModule(ModuleSource source) {
        super("Flag Detector", "Detects and displays server position corrections; it does not alter packets.",
                ModuleCategory.MISC, source);
    }

    @Override
    public void onEnable() {
        correctionCount = 0;
        lastCorrectionAt = 0L;
        lastCorrection = "No corrections detected";
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S08PacketPlayerPosLook)) return;
        correctionCount++;
        lastCorrectionAt = System.currentTimeMillis();
        lastCorrection = "Server position correction";
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        long elapsed = System.currentTimeMillis() - lastCorrectionAt;
        if (lastCorrectionAt == 0L || elapsed > displayTime.getValue() * 1000.0D) return;
        Minecraft mc = Minecraft.getMinecraft();
        String text = lastCorrection + (showCount.getValue() ? " (" + correctionCount + ")" : "")
                + (showElapsed.getValue()
                    ? " - " + String.format(java.util.Locale.ROOT, "%.1fs ago", elapsed / 1000.0D)
                    : "");
        int x = Math.min(xOffset.getValue().intValue(),
                Math.max(0, event.resolution.getScaledWidth() - mc.fontRendererObj.getStringWidth(text)));
        int y = Math.min(yOffset.getValue().intValue(),
                Math.max(0, event.resolution.getScaledHeight() - mc.fontRendererObj.FONT_HEIGHT));
        mc.fontRendererObj.drawStringWithShadow(text, x, y, 0xFFFF5555);
    }
}
