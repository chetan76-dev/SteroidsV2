package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.block.BlockOre;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import java.util.ArrayList;
import java.util.List;

public final class BlockEspModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 16.0, 4.0, 32.0, 1.0));
    private final List<BlockPos> ores = new ArrayList<BlockPos>();
    private int updateTicks;

    public BlockEspModule(ModuleSource source) {
        super("Block ESP", "Highlights nearby ore blocks through the world.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() {
        ores.clear();
        updateTicks = 0;
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        ores.clear();
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (++updateTicks < 10) return;
        updateTicks = 0;
        ores.clear();
        int r = range.getValue().intValue();
        BlockPos center = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x*x + y*y + z*z > r*r) continue;
                    BlockPos pos = center.add(x, y, z);
                    if (mc.theWorld.getBlockState(pos).getBlock() instanceof BlockOre) ores.add(pos);
                }
            }
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || ores.isEmpty()) return;
        RenderManager render = mc.getRenderManager();
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glLineWidth(1.25F);
        GL11.glColor4f(0.25F, 0.85F, 1.0F, 0.9F);
        for (BlockPos pos : ores) {
            AxisAlignedBB b = new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D).offset(
                    -render.viewerPosX, -render.viewerPosY, -render.viewerPosZ);
            drawBox(b);
        }
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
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
