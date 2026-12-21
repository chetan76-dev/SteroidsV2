package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public final class ItemEspModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 48.0, 8.0, 128.0, 1.0));

    public ItemEspModule(ModuleSource source) {
        super("Item ESP", "Draws outlines around nearby dropped items.",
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
        GL11.glLineWidth(1.25F);
        GL11.glColor4f(0.3F, 1.0F, 0.55F, 0.9F);
        for (Object object : mc.theWorld.loadedEntityList) {
            if (!(object instanceof EntityItem)) continue;
            EntityItem item = (EntityItem) object;
            if (mc.thePlayer.getDistanceToEntity(item) > range.getValue()) continue;
            AxisAlignedBB b = item.getEntityBoundingBox().offset(
                    -render.viewerPosX, -render.viewerPosY, -render.viewerPosZ);
            drawBox(b);
        }
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    private void drawBox(AxisAlignedBB b) {
        double x1=b.minX, y1=b.minY, z1=b.minZ, x2=b.maxX, y2=b.maxY, z2=b.maxZ;
        GL11.glBegin(GL11.GL_LINES);
        line(x1,y1,z1,x2,y1,z1); line(x1,y1,z1,x1,y1,z2);
        line(x2,y1,z1,x2,y1,z2); line(x1,y1,z2,x2,y1,z2);
        line(x1,y2,z1,x2,y2,z1); line(x1,y2,z1,x1,y2,z2);
        line(x2,y2,z1,x2,y2,z2); line(x1,y2,z2,x2,y2,z2);
        line(x1,y1,z1,x1,y2,z1); line(x2,y1,z1,x2,y2,z1);
        line(x1,y1,z2,x1,y2,z2); line(x2,y1,z2,x2,y2,z2);
        GL11.glEnd();
    }

    private void line(double x1,double y1,double z1,double x2,double y2,double z2) {
        GL11.glVertex3d(x1,y1,z1);
        GL11.glVertex3d(x2,y2,z2);
    }
}
