package com.steroidsv2.client.network;

import net.minecraft.network.Packet;
import net.minecraftforge.fml.common.eventhandler.Cancelable;
import net.minecraftforge.fml.common.eventhandler.Event;

@Cancelable
public final class PacketEvent extends Event {
    public enum Direction { INBOUND, OUTBOUND }
    public final Packet<?> packet;
    public final Direction direction;
    private long delayMillis;

    public PacketEvent(Packet<?> packet, Direction direction) {
        this.packet = packet;
        this.direction = direction;
    }

    public long getDelayMillis() { return delayMillis; }
    public void setDelayMillis(long delayMillis) {
        this.delayMillis = Math.max(0L, Math.min(5000L, delayMillis));
    }
}
