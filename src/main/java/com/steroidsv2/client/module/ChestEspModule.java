package com.steroidsv2.client.module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
public final class ChestEspModule extends ClientModule {
 public ChestEspModule(ModuleSource s){super("Chest ESP","Outlines loaded chest tile entities.",ModuleCategory.RENDER,s);}
 @Override public void onEnable(){MinecraftForge.EVENT_BUS.register(this);}
 @Override public void onDisable(){MinecraftForge.EVENT_BUS.unregister(this);}
 @SubscribeEvent public void render(RenderWorldLastEvent e){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||mc.theWorld==null)return;RenderManager rm=mc.getRenderManager();GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_LINE_BIT|GL11.GL_CURRENT_BIT|GL11.GL_DEPTH_BUFFER_BIT);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glLineWidth(1.5F);GL11.glColor4f(1F,.75F,.2F,.9F);for(TileEntity t:mc.theWorld.loadedTileEntityList){if(!(t instanceof TileEntityChest))continue;double x=t.getPos().getX()-rm.viewerPosX,y=t.getPos().getY()-rm.viewerPosY,z=t.getPos().getZ()-rm.viewerPosZ;box(new AxisAlignedBB(x,y,z,x+1,y+1,z+1));}GL11.glPopAttrib();}
 private void box(AxisAlignedBB b){double x=b.minX,y=b.minY,z=b.minZ,X=b.maxX,Y=b.maxY,Z=b.maxZ;GL11.glBegin(GL11.GL_LINES);edge(x,y,z,X,y,z);edge(x,y,z,x,y,Z);edge(X,y,z,X,y,Z);edge(x,y,Z,X,y,Z);edge(x,Y,z,X,Y,z);edge(x,Y,z,x,Y,Z);edge(X,Y,z,X,Y,Z);edge(x,Y,Z,X,Y,Z);edge(x,y,z,x,Y,z);edge(X,y,z,X,Y,z);edge(x,y,Z,x,Y,Z);edge(X,y,Z,X,Y,Z);GL11.glEnd();}
 private void edge(double x,double y,double z,double X,double Y,double Z){GL11.glVertex3d(x,y,z);GL11.glVertex3d(X,Y,Z);}
}