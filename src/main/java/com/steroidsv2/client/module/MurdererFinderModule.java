package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class MurdererFinderModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 32.0, 8.0, 128.0, 4.0));
    private final NumberSetting maxEntries = addSetting(
            new NumberSetting("Max entries", 5.0, 1.0, 15.0, 1.0));
    private final List<Suspect> possible = new ArrayList<Suspect>();

    public MurdererFinderModule(ModuleSource source) {
        super("Murderer Finder", "Lists nearby players visibly holding swords.",
                ModuleCategory.FUN, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        possible.clear();
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        possible.clear();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer player = (EntityPlayer) object;
            if (player == mc.thePlayer || player.isDead
                    || mc.thePlayer.getDistanceToEntity(player) > range.getValue()) continue;
            ItemStack held = player.getHeldItem();
            if (held != null && held.getItem() instanceof ItemSword) {
                possible.add(new Suspect(player.getName(),
                        mc.thePlayer.getDistanceToEntity(player)));
            }
        }
        Collections.sort(possible, new Comparator<Suspect>() {
            @Override public int compare(Suspect first, Suspect second) {
                return Double.compare(first.distance, second.distance);
            }
        });
        while (possible.size() > maxEntries.getValue().intValue()) {
            possible.remove(possible.size() - 1);
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        int y = 8;
        for (Suspect suspect : possible) {
            String label = "Possible murderer: " + suspect.name + " ("
                    + Math.round(suspect.distance) + " blocks)";
            mc.fontRendererObj.drawStringWithShadow(label,
                    event.resolution.getScaledWidth() - mc.fontRendererObj.getStringWidth(label) - 8,
                    y, 0xFFFF5555);
            y += 10;
        }
    }

    private static final class Suspect {
        final String name;
        final double distance;
        Suspect(String name, double distance) {
            this.name = name;
            this.distance = distance;
        }
    }
}
