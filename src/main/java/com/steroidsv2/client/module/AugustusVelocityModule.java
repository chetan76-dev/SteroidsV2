package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;

public final class AugustusVelocityModule extends ClientModule {
    private final ModeSetting mode = addSetting(
            new ModeSetting("Mode", "Reduce", "Reduce", "Cancel"));
    private final NumberSetting horizontal = addSetting(
            new NumberSetting("Horizontal", 0.0, 0.0, 100.0, 1.0));
    private final NumberSetting vertical = addSetting(
            new NumberSetting("Vertical", 0.0, 0.0, 100.0, 1.0));
    private final NumberSetting chance = addSetting(
            new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0));
    private final Random random = new Random();

    public AugustusVelocityModule(ModuleSource source) {
        super("Velocity", "Augustus-style packet velocity reduction.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S12PacketEntityVelocity)) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.packet;
        if (packet.getEntityID() != mc.thePlayer.getEntityId()
                || random.nextDouble() * 100.0D > chance.getValue()) return;
        if ("Cancel".equals(mode.getValue())) {
            event.setCanceled(true);
            return;
        }
        double h = horizontal.getValue() / 100.0D;
        double v = vertical.getValue() / 100.0D;
        event.setPacket(new S12PacketEntityVelocity(packet.getEntityID(),
                packet.getMotionX() / 8000.0D * h,
                packet.getMotionY() / 8000.0D * v,
                packet.getMotionZ() / 8000.0D * h));
    }
}
