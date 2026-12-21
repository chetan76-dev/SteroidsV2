package com.steroidsv2.client.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.Packet;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import java.util.ArrayDeque;
import java.util.Queue;
import java.nio.channels.ClosedChannelException;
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
                    private final Queue<DelayedRead> delayedInbound =
                            new ArrayDeque<DelayedRead>();
                    private long lastInboundReleaseNanos;
                    private boolean inboundDrainScheduled;
                    private io.netty.util.concurrent.ScheduledFuture<?> inboundDrainFuture;
                    private final Queue<DelayedWrite> delayedOutbound =
                            new ArrayDeque<DelayedWrite>();
                    private long lastOutboundReleaseNanos;
                    private boolean outboundDrainScheduled;
                    private io.netty.util.concurrent.ScheduledFuture<?> outboundDrainFuture;

                    @Override
                    public void channelRead(final ChannelHandlerContext ctx, final Object msg)
                            throws Exception {
                        if (!(msg instanceof Packet)) {
                            if (!delayedInbound.isEmpty()) {
                                enqueueInbound(ctx, msg, 0L);
                                return;
                            }
                            super.channelRead(ctx, msg);
                            return;
                        }

                        // Let every packet be inspected at arrival time. Delayed packets
                        // are then released in arrival order, each respecting its own delay.
                        PacketEvent packetEvent = new PacketEvent((Packet<?>) msg,
                                PacketEvent.Direction.INBOUND);
                        MinecraftForge.EVENT_BUS.post(packetEvent);
                        if (packetEvent.isCanceled()) return;

                        final Object forwarded = packetEvent.packet;
                        if (!delayedInbound.isEmpty() || packetEvent.getDelayMillis() > 0L) {
                            enqueueInbound(ctx, forwarded, packetEvent.getDelayMillis());
                            return;
                        }
                        super.channelRead(ctx, forwarded);
                    }

                    private void enqueueInbound(final ChannelHandlerContext ctx,
                                                final Object message, long delayMillis) {
                        long now = System.nanoTime();
                        long requestedRelease = now + TimeUnit.MILLISECONDS.toNanos(delayMillis);
                        long releaseAt = Math.max(requestedRelease, lastInboundReleaseNanos);
                        lastInboundReleaseNanos = releaseAt;
                        delayedInbound.add(new DelayedRead(message, releaseAt));
                        scheduleInboundDrain(ctx);
                    }

                    private void scheduleInboundDrain(final ChannelHandlerContext ctx) {
                        if (inboundDrainScheduled || delayedInbound.isEmpty()) return;
                        inboundDrainScheduled = true;
                        long waitNanos = Math.max(0L,
                                delayedInbound.peek().releaseAtNanos - System.nanoTime());
                        inboundDrainFuture = ctx.executor().schedule(new Runnable() {
                            @Override public void run() {
                                inboundDrainScheduled = false;
                                inboundDrainFuture = null;
                                long now = System.nanoTime();
                                while (!delayedInbound.isEmpty()
                                        && delayedInbound.peek().releaseAtNanos <= now) {
                                    ctx.fireChannelRead(delayedInbound.poll().message);
                                }
                                if (delayedInbound.isEmpty()) {
                                    lastInboundReleaseNanos = 0L;
                                } else {
                                    scheduleInboundDrain(ctx);
                                }
                            }
                        }, waitNanos, TimeUnit.NANOSECONDS);
                    }

                    @Override
                    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
                        delayedInbound.clear();
                        lastInboundReleaseNanos = 0L;
                        inboundDrainScheduled = false;
                        if (inboundDrainFuture != null) {
                            inboundDrainFuture.cancel(false);
                            inboundDrainFuture = null;
                        }
                        failDelayedOutbound();
                        super.channelInactive(ctx);
                    }

                    @Override
                    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
                        failDelayedOutbound();
                        delayedInbound.clear();
                        if (inboundDrainFuture != null) {
                            inboundDrainFuture.cancel(false);
                            inboundDrainFuture = null;
                        }
                        super.handlerRemoved(ctx);
                    }

                    private void enqueueOutbound(final ChannelHandlerContext ctx,
                                                 Object message, ChannelPromise promise,
                                                 long delayMillis) {
                        long now = System.nanoTime();
                        long requestedRelease = now + TimeUnit.MILLISECONDS.toNanos(delayMillis);
                        long releaseAt = Math.max(requestedRelease, lastOutboundReleaseNanos);
                        lastOutboundReleaseNanos = releaseAt;
                        delayedOutbound.add(new DelayedWrite(message, promise, releaseAt));
                        scheduleOutboundDrain(ctx);
                    }

                    private void scheduleOutboundDrain(final ChannelHandlerContext ctx) {
                        if (outboundDrainScheduled || delayedOutbound.isEmpty()) return;
                        outboundDrainScheduled = true;
                        long waitNanos = Math.max(0L,
                                delayedOutbound.peek().releaseAtNanos - System.nanoTime());
                        outboundDrainFuture = ctx.executor().schedule(new Runnable() {
                            @Override public void run() {
                                outboundDrainScheduled = false;
                                outboundDrainFuture = null;
                                long now = System.nanoTime();
                                while (!delayedOutbound.isEmpty()
                                        && delayedOutbound.peek().releaseAtNanos <= now) {
                                    DelayedWrite write = delayedOutbound.poll();
                                    if (!write.promise.isCancelled()) {
                                        ctx.writeAndFlush(write.message, write.promise);
                                    }
                                }
                                if (delayedOutbound.isEmpty()) {
                                    lastOutboundReleaseNanos = 0L;
                                } else {
                                    scheduleOutboundDrain(ctx);
                                }
                            }
                        }, waitNanos, TimeUnit.NANOSECONDS);
                    }

                    private void failDelayedOutbound() {
                        while (!delayedOutbound.isEmpty()) {
                            DelayedWrite write = delayedOutbound.poll();
                            if (!write.promise.isDone()) {
                                write.promise.tryFailure(new ClosedChannelException());
                            }
                        }
                        lastOutboundReleaseNanos = 0L;
                        outboundDrainScheduled = false;
                        if (outboundDrainFuture != null) {
                            outboundDrainFuture.cancel(false);
                            outboundDrainFuture = null;
                        }
                    }

                    @Override
                    public void write(final ChannelHandlerContext ctx, final Object msg,
                                      final ChannelPromise promise) throws Exception {
                        if (!(msg instanceof Packet)) {
                            if (!delayedOutbound.isEmpty()) {
                                enqueueOutbound(ctx, msg, promise, 0L);
                                return;
                            }
                            super.write(ctx, msg, promise);
                            return;
                        }
                        PacketEvent packetEvent = new PacketEvent((Packet<?>) msg,
                                PacketEvent.Direction.OUTBOUND);
                        MinecraftForge.EVENT_BUS.post(packetEvent);
                        if (packetEvent.isCanceled()) {
                            promise.setSuccess();
                            return;
                        }
                        Object forwarded = packetEvent.packet;
                        long delayMillis = packetEvent.getDelayMillis();
                        if (!delayedOutbound.isEmpty() || delayMillis > 0L) {
                            enqueueOutbound(ctx, forwarded, promise, delayMillis);
                            return;
                        }
                        super.write(ctx, forwarded, promise);
                    }
                });
            }
        });
    }

    private static final class DelayedRead {
        private final Object message;
        private final long releaseAtNanos;

        private DelayedRead(Object message, long releaseAtNanos) {
            this.message = message;
            this.releaseAtNanos = releaseAtNanos;
        }
    }

    private static final class DelayedWrite {
        private final Object message;
        private final ChannelPromise promise;
        private final long releaseAtNanos;

        private DelayedWrite(Object message, ChannelPromise promise, long releaseAtNanos) {
            this.message = message;
            this.promise = promise;
            this.releaseAtNanos = releaseAtNanos;
        }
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
