package com.steroidsv2.client.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.Packet;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import java.util.concurrent.TimeUnit;

public final class PacketHook {
    public static final PacketHook INSTANCE = new PacketHook();
    private static final String HANDLER_NAME = "steroidsv2_packet_hook";

    private PacketHook() { }

    @SubscribeEvent
    public void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        final Channel channel = event.manager.channel();
        channel.eventLoop().execute(new Runnable() {
            @Override public void run() {
                if (channel.pipeline().get(HANDLER_NAME) != null
                        || channel.pipeline().get("packet_handler") == null) return;
                channel.pipeline().addBefore("packet_handler", HANDLER_NAME,
                        new ChannelDuplexHandler() {
                    @Override
                    public void channelRead(final ChannelHandlerContext ctx, final Object msg)
                            throws Exception {
                        if (!(msg instanceof Packet)) {
                            super.channelRead(ctx, msg);
                            return;
                        }
                        PacketEvent event = new PacketEvent((Packet<?>) msg,
                                PacketEvent.Direction.INBOUND);
                        MinecraftForge.EVENT_BUS.post(event);
                        if (event.isCanceled()) return;
                        final Object forwarded = event.packet;
                        if (event.getDelayMillis() > 0L) {
                            ctx.executor().schedule(new Runnable() {
                                @Override public void run() { ctx.fireChannelRead(forwarded); }
                            }, event.getDelayMillis(), TimeUnit.MILLISECONDS);
                            return;
                        }
                        super.channelRead(ctx, forwarded);
                    }

                    @Override
                    public void write(final ChannelHandlerContext ctx, final Object msg,
                                      final ChannelPromise promise) throws Exception {
                        if (!(msg instanceof Packet)) {
                            super.write(ctx, msg, promise);
                            return;
                        }
                        PacketEvent event = new PacketEvent((Packet<?>) msg,
                                PacketEvent.Direction.OUTBOUND);
                        MinecraftForge.EVENT_BUS.post(event);
                        if (event.isCanceled()) {
                            promise.setSuccess();
                            return;
                        }
                        final Object forwarded = event.packet;
                        if (event.getDelayMillis() > 0L) {
                            ctx.executor().schedule(new Runnable() {
                                @Override public void run() { ctx.write(forwarded, promise); }
                            }, event.getDelayMillis(), TimeUnit.MILLISECONDS);
                            return;
                        }
                        super.write(ctx, forwarded, promise);
                    }
                });
            }
        });
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        final Channel channel = event.manager.channel();
        if (channel == null) return;
        channel.eventLoop().execute(new Runnable() {
            @Override public void run() {
                if (channel.pipeline().get(HANDLER_NAME) != null) {
                    channel.pipeline().remove(HANDLER_NAME);
                }
            }
        });
    }
}
