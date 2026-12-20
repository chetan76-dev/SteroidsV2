package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.List;

public final class FriendFinderModule extends ClientModule {
    private final List<String> nearby = new ArrayList<String>();

    public FriendFinderModule(ModuleSource source) {
        super("Friend Finder", "Shows nearby players from your Friends list.",
                ModuleCategory.MISC, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        nearby.clear();
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        nearby.clear();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer player = (EntityPlayer) object;
            if (player != mc.thePlayer && TargetFilters.friends.contains(
                    player.getName().toLowerCase(java.util.Locale.ROOT))) {
                nearby.add(player.getName());
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        int y = 8;
        for (String name : nearby) {
            String label = "Friend: " + name;
            mc.fontRendererObj.drawStringWithShadow(label,
                    event.resolution.getScaledWidth() - mc.fontRendererObj.getStringWidth(label) - 8,
                    y, 0xFF55DDEE);
            y += 10;
        }
    }
}
