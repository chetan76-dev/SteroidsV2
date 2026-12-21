package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEntityId;
import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class LagRangeModule extends ClientModule {
    private final NumberSetting minimum = addSetting(
            new NumberSetting("Minimum range", 3.0, 1.0, 8.0, 0.25));
    private final NumberSetting maximum = addSetting(
            new NumberSetting("Maximum range", 6.0, 1.0, 12.0, 0.25));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ms)", 80.0, 10.0, 300.0, 10.0));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private volatile Set<Integer> targetIds = Collections.emptySet();
    private volatile long cachedDelayMillis;

    public LagRangeModule(ModuleSource source) {
        super("Lag Range", "Delays nearby player updates inside a configurable range window.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        targetIds = Collections.emptySet();
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        targetIds = Collections.emptySet();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            targetIds = Collections.emptySet();
            return;
        }
        cachedDelayMillis = delay.getValue().longValue();
        Set<Integer> ids = new HashSet<Integer>();
        double min = minimum.getValue();
        double max = Math.max(min, maximum.getValue());
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer || target.isDead || target.getHealth() <= 0.0F) continue;
            if (TargetFilters.isFriend(target.getName())) continue;
            if (TargetFilters.ignoreInvisible && target.isInvisible()) continue;
            if (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(target)) continue;
            if (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null)) continue;
            if (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(target)) continue;
            double distance = mc.thePlayer.getDistanceToEntity(target);
            if (distance >= min && distance <= max) ids.add(target.getEntityId());
        }
        targetIds = ids;
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND) return;
        if (!(event.packet instanceof S14PacketEntity)
                && !(event.packet instanceof S18PacketEntityTeleport)) return;
        int entityId = PacketEntityId.get(event.packet);
        if (entityId >= 0 && targetIds.contains(entityId)) {
            event.setDelayMillis(cachedDelayMillis);
        }
    }
}
