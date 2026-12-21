package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.concurrent.ThreadLocalRandom;

public final class AugustusVelocityModule extends ClientModule {
    private final ModeSetting mode = addSetting(
            new ModeSetting("Mode", "Reduce", "Reduce", "Cancel"));
    private final NumberSetting horizontal = addSetting(
            new NumberSetting("Horizontal", 0.0, 0.0, 100.0, 1.0));
    private final NumberSetting vertical = addSetting(
            new NumberSetting("Vertical", 0.0, 0.0, 100.0, 1.0));
    private final NumberSetting chance = addSetting(
            new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0));

    private volatile int localEntityId = -1;
    private volatile double cachedHorizontal;
    private volatile double cachedVertical;
    private volatile double cachedChance = 100.0D;
    private volatile boolean cancelVelocity;

    public AugustusVelocityModule(ModuleSource source) {
        super("Velocity", "Augustus-style packet velocity reduction.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        localEntityId = -1;
        // Populate the packet-thread snapshot immediately. Without this,
        // a velocity packet arriving before the first client tick would use
        // Java's zero defaults and be reduced to zero unintentionally.
        cachedHorizontal = horizontal.getValue() / 100.0D;
        cachedVertical = vertical.getValue() / 100.0D;
        cachedChance = chance.getValue();
        cancelVelocity = "Cancel".equals(mode.getValue());
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        localEntityId = -1;
        cachedHorizontal = 1.0D;
        cachedVertical = 1.0D;
        cachedChance = 100.0D;
        cancelVelocity = false;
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
        cachedHorizontal = horizontal.getValue() / 100.0D;
        cachedVertical = vertical.getValue() / 100.0D;
        cachedChance = chance.getValue();
        cancelVelocity = "Cancel".equals(mode.getValue());
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S12PacketEntityVelocity)) return;
        S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.packet;
        int playerId = localEntityId;
        if (playerId < 0 || packet.getEntityID() != playerId
                || ThreadLocalRandom.current().nextDouble(100.0D) >= cachedChance) return;
        if (cancelVelocity) {
            event.setCanceled(true);
            return;
        }
        event.setPacket(new S12PacketEntityVelocity(packet.getEntityID(),
                packet.getMotionX() / 8000.0D * cachedHorizontal,
                packet.getMotionY() / 8000.0D * cachedVertical,
                packet.getMotionZ() / 8000.0D * cachedHorizontal));
    }
}
