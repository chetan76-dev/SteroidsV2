package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public final class ChamsModule extends ClientModule {
    public ChamsModule(ModuleSource source) {
        super("Chams", "Renders other player models through solid blocks.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onRenderPre(RenderLivingEvent.Pre event) {
        if (!(event.entity instanceof EntityPlayer)
                || event.entity == Minecraft.getMinecraft().thePlayer) return;
        // Preserve the renderer's incoming state rather than assuming depth
        // testing and the default color were enabled before this entity.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT
                | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 0.35F, 0.35F, 1.0F);
    }

    @SubscribeEvent
    public void onRenderPost(RenderLivingEvent.Post event) {
        if (!(event.entity instanceof EntityPlayer)
                || event.entity == Minecraft.getMinecraft().thePlayer) return;
        GL11.glPopAttrib();
    }
}
