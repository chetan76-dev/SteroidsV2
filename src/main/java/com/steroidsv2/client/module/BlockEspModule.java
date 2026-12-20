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
 private final NumberSetting range=addSetting(new NumberSetting("Range",16,4,32,1));
 private final List<BlockPos> ores=new ArrayList<BlockPos>(); private int ticks;
 public BlockEspModule(ModuleSource s){super("Block ESP","Highlights nearby ore blocks through the world.",ModuleCategory.RENDER,s);}
 @Override public void onEnable(){ores.clear();ticks=0;MinecraftForge.EVENT_BUS.register(this);}
 @Override public void onDisable(){MinecraftForge.EVENT_BUS.unregister(this);ores.clear();}
 @Override public void onClientTick(){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||mc.theWorld==null||++ticks<10)return;ticks=0;ores.clear();int r=range.getValue().intValue();BlockPos c=new BlockPos(mc.thePlayer.posX,mc.thePlayer.posY,mc.thePlayer.posZ);for(int x=-r;x<=r;x++)for(int y=-r;y<=r;y++)for(int z=-r;z<=r;z++){if(x*x+y*y+z*z>r*r)continue;BlockPos p=c.add(x,y,z);if(mc.theWorld.getBlockState(p).getBlock() instanceof BlockOre)ores.add(p);}}
 @SubscribeEvent public void render(RenderWorldLastEvent e){Minecraft mc=Minecraft.getMinecraft();if(mc.thePlayer==null||mc.theWorld==null)return;RenderManager rm=mc.getRenderManager();GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_LINE_BIT|GL11.GL_CURRENT_BIT|GL11.GL_DEPTH_BUFFER_BIT);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glLineWidth(1.25F);GL11.glColor4f(.25F,.85F,1F,.9F);for(BlockPos p:ores){double x=p.getX()-rm.viewerPosX,y=p.getY()-rm.viewerPosY,z=p.getZ()-rm.viewerPosZ;box(new AxisAlignedBB(x,y,z,x+1,y+1,z+1));}GL11.glPopAttrib();}
 private void box(AxisAlignedBB b){double x=b.minX,y=b.minY,z=b.minZ,X=b.maxX,Y=b.maxY,Z=b.maxZ;GL11.glBegin(GL11.GL_LINES);edge(x,y,z,X,y,z);edge(x,y,z,x,y,Z);edge(X,y,z,X,y,Z);edge(x,y,Z,X,y,Z);edge(x,Y,z,X,Y,z);edge(x,Y,z,x,Y,Z);edge(X,Y,z,X,Y,Z);edge(x,Y,Z,X,Y,Z);edge(x,y,z,x,Y,z);edge(X,y,z,X,Y,z);edge(x,y,Z,x,Y,Z);edge(X,y,Z,X,Y,Z);GL11.glEnd();}
 private void edge(double x,double y,double z,double X,double Y,double Z){GL11.glVertex3d(x,y,z);GL11.glVertex3d(X,Y,Z);}
}