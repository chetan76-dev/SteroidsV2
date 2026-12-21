package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Simple independent 80/80 knockback profile. Horizontal and vertical
 * components are each retained at 80 percent of the server velocity packet.
 */
public final class EightyEightyVelocityModule extends ClientModule {
    private final NumberSetting horizontal = addSetting(
            new NumberSetting("Horizontal", 80.0, 0.0, 100.0, 1.0));
    private final NumberSetting vertical = addSetting(
            new NumberSetting("Vertical", 80.0, 0.0, 100.0, 1.0));
    private volatile int localEntityId = -1;
    private volatile double horizontalScale = 0.80;
    private volatile double verticalScale = 0.80;

    public EightyEightyVelocityModule() {
        super("80%-80% Velocity", "Keeps 80% horizontal and 80% vertical incoming knockback.",
                ModuleCategory.COMBAT, ModuleSource.CUSTOM);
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
        horizontalScale = horizontal.getValue() / 100.0;
        verticalScale = vertical.getValue() / 100.0;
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
        horizontalScale = horizontal.getValue() / 100.0;
        verticalScale = vertical.getValue() / 100.0;
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S12PacketEntityVelocity)) return;
        S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.packet;
        int entityId = localEntityId;
        if (entityId < 0 || packet.getEntityID() != entityId) return;

        int x = (int) Math.round(packet.getMotionX() * horizontalScale);
        int y = (int) Math.round(packet.getMotionY() * verticalScale);
        int z = (int) Math.round(packet.getMotionZ() * horizontalScale);
        event.setPacket(new S12PacketEntityVelocity(entityId, x, y, z));
    }
}
