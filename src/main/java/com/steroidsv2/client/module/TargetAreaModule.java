package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public final class TargetAreaModule extends ClientModule {
    private final NumberSetting fov = addSetting(
            new NumberSetting("FOV", 90.0, 10.0, 180.0, 5.0));
    private final NumberSetting opacity = addSetting(
            new NumberSetting("Opacity", 75.0, 10.0, 100.0, 5.0));
    private final NumberSetting lineWidth = addSetting(
            new NumberSetting("Line width", 1.0, 1.0, 4.0, 0.5));
    private final BooleanSetting showInDebug = addSetting(
            new BooleanSetting("Show with debug HUD", false));

    public TargetAreaModule(ModuleSource source) {
        super("Target Area", "Draws a visual FOV guide around the crosshair.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || (mc.gameSettings.showDebugInfo && !showInDebug.getValue())) return;
        float radius = (float) (Math.min(event.resolution.getScaledWidth(),
                event.resolution.getScaledHeight()) * fov.getValue() / 360.0D);
        float cx = event.resolution.getScaledWidth() / 2.0F;
        float cy = event.resolution.getScaledHeight() / 2.0F;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LINE_BIT);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 0.25F, 0.25F,
                (float) (opacity.getValue() / 100.0D));
        GL11.glLineWidth(lineWidth.getValue().floatValue());
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 64; i++) {
            double angle = Math.PI * 2.0D * i / 64.0D;
            GL11.glVertex2d(cx + Math.cos(angle) * radius,
                    cy + Math.sin(angle) * radius);
        }
        GL11.glEnd();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }
}
