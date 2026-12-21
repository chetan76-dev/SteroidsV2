package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public final class TrajectoriesModule extends ClientModule {
    private final NumberSetting length = addSetting(
            new NumberSetting("Path length", 40.0, 5.0, 100.0, 5.0));

    public TrajectoriesModule(ModuleSource source) {
        super("Trajectories", "Draws predicted paths for nearby projectiles.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        RenderManager render = mc.getRenderManager();
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LINE_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glLineWidth(1.5F);
        for (Object object : mc.theWorld.loadedEntityList) {
            if (!(object instanceof Entity)) continue;
            Entity entity = (Entity) object;
            if (!(entity instanceof EntityArrow || entity instanceof EntityThrowable
                    || entity instanceof EntityFireball)) continue;
            if (mc.thePlayer.getDistanceToEntity(entity) > 96.0D) continue;
            double gravity = entity instanceof EntityArrow ? 0.05D
                    : entity instanceof EntityFireball ? 0.0D : 0.03D;
            GL11.glColor4f(1.0F, 0.75F, 0.25F, 0.9F);
            GL11.glBegin(GL11.GL_LINE_STRIP);
            double x = entity.posX - render.viewerPosX;
            double y = entity.posY - render.viewerPosY;
            double z = entity.posZ - render.viewerPosZ;
            double mx = entity.motionX, my = entity.motionY, mz = entity.motionZ;
            GL11.glVertex3d(x, y, z);
            int steps = length.getValue().intValue();
            for (int i = 0; i < steps; i++) {
                x += mx; y += my; z += mz;
                GL11.glVertex3d(x, y, z);
                mx *= 0.99D; my = my * 0.99D - gravity; mz *= 0.99D;
            }
            GL11.glEnd();
        }
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }
}
