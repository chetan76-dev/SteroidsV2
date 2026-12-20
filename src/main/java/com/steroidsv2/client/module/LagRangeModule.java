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

public final class LagRangeModule extends ClientModule {
    private final NumberSetting minimum = addSetting(
            new NumberSetting("Minimum range", 3.0, 1.0, 8.0, 0.25));
    private final NumberSetting maximum = addSetting(
            new NumberSetting("Maximum range", 6.0, 1.0, 12.0, 0.25));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ms)", 80.0, 10.0, 300.0, 10.0));

    public LagRangeModule(ModuleSource source) {
        super("Lag Range", "Delays nearby player updates inside a configurable range window.",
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
        double distance = mc.thePlayer.getDistanceToEntity(entity);
        if (distance >= minimum.getValue() && distance <= maximum.getValue()) {
            event.setDelayMillis(delay.getValue().longValue());
        }
    }
}
