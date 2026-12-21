package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Scales the local player's horizontal S12 velocity before vanilla applies it.
 * This avoids multiplying unrelated residual motion on a later client tick.
 */
public final class MoreKBModule extends ClientModule {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Horizontal multiplier", 1.35, 1.0, 2.5, 0.05));
    private volatile int localEntityId = -1;
    private volatile double cachedMultiplier = 1.35;

    public MoreKBModule(ModuleSource source) {
        super("More KB", "Amplifies horizontal knockback in the incoming velocity packet.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        localEntityId = -1;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        localEntityId = -1;
        cachedMultiplier = multiplier.getValue();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            localEntityId = -1;
            return;
        }
        localEntityId = mc.thePlayer.getEntityId();
        cachedMultiplier = multiplier.getValue();
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S12PacketEntityVelocity)) return;
        S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.packet;
        int entityId = localEntityId;
        if (entityId < 0 || packet.getEntityID() != entityId) return;

        int x = (int) Math.round(packet.getMotionX() * cachedMultiplier);
        int z = (int) Math.round(packet.getMotionZ() * cachedMultiplier);
        event.setPacket(new S12PacketEntityVelocity(entityId, x, packet.getMotionY(), z));
    }
}
