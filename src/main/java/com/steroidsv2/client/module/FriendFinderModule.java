package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.steroidsv2.client.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class FriendFinderModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 64.0, 8.0, 256.0, 4.0));
    private final NumberSetting maxEntries = addSetting(
            new NumberSetting("Max entries", 8.0, 1.0, 20.0, 1.0));
    private final List<FriendEntry> nearby = new ArrayList<FriendEntry>();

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
            if (player == mc.thePlayer || player.isDead
                    || mc.thePlayer.getDistanceToEntity(player) > range.getValue()
                    || !TargetFilters.friends.contains(
                    player.getName().toLowerCase(java.util.Locale.ROOT))) continue;
            nearby.add(new FriendEntry(player.getName(),
                    mc.thePlayer.getDistanceToEntity(player)));
        }
        Collections.sort(nearby, new Comparator<FriendEntry>() {
            @Override public int compare(FriendEntry first, FriendEntry second) {
                return Double.compare(first.distance, second.distance);
            }
        });
        while (nearby.size() > maxEntries.getValue().intValue()) {
            nearby.remove(nearby.size() - 1);
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        int y = 8;
        for (FriendEntry friend : nearby) {
            String label = "Friend: " + friend.name + " (" + Math.round(friend.distance) + " blocks)";
            mc.fontRendererObj.drawStringWithShadow(label,
                    event.resolution.getScaledWidth() - mc.fontRendererObj.getStringWidth(label) - 8,
                    y, 0xFF55DDEE);
            y += 10;
        }
    }

    private static final class FriendEntry {
        final String name;
        final double distance;
        FriendEntry(String name, double distance) {
            this.name = name;
            this.distance = distance;
        }
    }
}
