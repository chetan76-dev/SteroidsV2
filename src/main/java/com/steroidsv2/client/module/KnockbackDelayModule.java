package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class KnockbackDelayModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ms)", 100.0, 0.0, 500.0, 10.0));

    public KnockbackDelayModule(ModuleSource source) {
        super("Knockback Delay", "Delays incoming player velocity packets.",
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
        if (packet.getEntityID() != mc.thePlayer.getEntityId()) return;
        event.setDelayMillis(delay.getValue().longValue());
    }
}
