package com.steroidsv2.client.module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public final class NameTagsModule extends ClientModule {
 public NameTagsModule(ModuleSource s){super("Name Tags","Displays player names and health above player models.",ModuleCategory.RENDER,s);}
 @Override public void onEnable(){MinecraftForge.EVENT_BUS.register(this);}
 @Override public void onDisable(){MinecraftForge.EVENT_BUS.unregister(this);}
 @SubscribeEvent public void render(RenderLivingEvent.Specials.Pre e){if(!(e.entity instanceof EntityPlayer)||e.entity==Minecraft.getMinecraft().thePlayer)return;EntityPlayer p=(EntityPlayer)e.entity;Minecraft mc=Minecraft.getMinecraft();e.setCanceled(true);String label=p.getName()+" "+String.format(java.util.Locale.US,"%.1f",p.getHealth());RenderManager rm=mc.getRenderManager();GlStateManager.pushMatrix();GlStateManager.translate(e.x,e.y+p.height+.5D,e.z);GlStateManager.rotate(-rm.playerViewY,0,1,0);GlStateManager.rotate(rm.playerViewX,1,0,0);GlStateManager.scale(-.02666667F,-.02666667F,.02666667F);int w=mc.fontRendererObj.getStringWidth(label)/2;Gui.drawRect(-w-2,-2,w+2,mc.fontRendererObj.FONT_HEIGHT+2,0x66000000);mc.fontRendererObj.drawStringWithShadow(label,-w,0,0xFFFFFFFF);GlStateManager.popMatrix();}
}