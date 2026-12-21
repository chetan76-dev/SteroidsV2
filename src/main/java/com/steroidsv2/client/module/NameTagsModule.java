package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public final class NameTagsModule extends ClientModule {
    public NameTagsModule(ModuleSource source) {
        super("Name Tags", "Displays player names and health above player models.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void render(RenderLivingEvent.Specials.Pre event) {
        if (!(event.entity instanceof EntityPlayer)
                || event.entity == Minecraft.getMinecraft().thePlayer) return;

        EntityPlayer player = (EntityPlayer) event.entity;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || player.isDead) return;

        event.setCanceled(true);
        String label = player.getName() + " "
                + String.format(java.util.Locale.US, "%.1f", player.getHealth());
        RenderManager render = mc.getRenderManager();

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(event.x, event.y + player.height + 0.5D, event.z);
            GlStateManager.rotate(-render.playerViewY, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(render.playerViewX, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);

            int width = mc.fontRendererObj.getStringWidth(label) / 2;
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            Gui.drawRect(-width - 2, -2, width + 2,
                    mc.fontRendererObj.FONT_HEIGHT + 2, 0x66000000);
            mc.fontRendererObj.drawStringWithShadow(label, -width, 0, 0xFFFFFFFF);
        } finally {
            GlStateManager.popMatrix();
            GL11.glPopAttrib();
        }
    }
}
