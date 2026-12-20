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
import java.util.List;

public final class MurdererFinderModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 32.0, 8.0, 128.0, 4.0));
    private final List<String> possible = new ArrayList<String>();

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
            if (held != null && held.getItem() instanceof ItemSword) possible.add(player.getName());
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        int y = 8;
        for (String name : possible) {
            mc.fontRendererObj.drawStringWithShadow("Possible murderer: " + name,
                    event.resolution.getScaledWidth() - mc.fontRendererObj.getStringWidth(
                            "Possible murderer: " + name) - 8, y, 0xFFFF5555);
            y += 10;
        }
    }
}
