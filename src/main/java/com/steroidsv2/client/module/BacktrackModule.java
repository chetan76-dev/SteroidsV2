package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.network.PacketEntityId;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class BacktrackModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ms)", 100.0, 20.0, 400.0, 10.0));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 6.0, 2.0, 10.0, 0.25));

    public BacktrackModule(ModuleSource source) {
        super("Backtrack", "Delays nearby player position updates to retain recent positions.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        int entityId = -1;
        if (event.packet instanceof S14PacketEntity) {
            entityId = PacketEntityId.get(event.packet);
        } else if (event.packet instanceof S18PacketEntityTeleport) {
            entityId = PacketEntityId.get(event.packet);
        }
        if (entityId < 0) return;
        Entity entity = mc.theWorld.getEntityByID(entityId);
        if (!(entity instanceof EntityPlayer) || entity == mc.thePlayer) return;
        if (mc.thePlayer.getDistanceToEntity(entity) > range.getValue()) return;
        event.setDelayMillis(delay.getValue().longValue());
    }
}
