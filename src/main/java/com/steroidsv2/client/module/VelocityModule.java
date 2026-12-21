package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Packet-level velocity control. Player/world state is sampled on the client
 * thread; the Netty packet callback only uses cached primitive values.
 */
public final class VelocityModule extends ClientModule {
    private final ModeSetting mode = addSetting(new ModeSetting(
            "Mode", "Regular", "Regular", "Jump", "Reduce", "Ignore"));
    private final NumberSetting chance = addSetting(
            new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0));
    private final BooleanSetting requireForward = addSetting(
            new BooleanSetting("Moving forward", false));
    private final BooleanSetting requireMouse = addSetting(
            new BooleanSetting("Mouse pressed", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Holding weapon", false));
    private final BooleanSetting requireTarget = addSetting(
            new BooleanSetting("Looking at player", false));
    private final ModeSetting ignoreVertical = addSetting(new ModeSetting(
            "Ignore vertical", "Never", "Never", "Only in air", "Always"));
    private final BooleanSetting reduceMultiple = addSetting(
            new BooleanSetting("Allow for double-clicks", false));
    private final NumberSetting reduceDelay = addSetting(
            new NumberSetting("Reduce delay (ticks)", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting reduceTo = addSetting(
            new NumberSetting("Reduce to", 35.0, 0.0, 100.0, 1.0));
    private final NumberSetting fov = addSetting(
            new NumberSetting("FOV", 360.0, 0.0, 360.0, 1.0));
    private final NumberSetting jumpChance = addSetting(
            new NumberSetting("Jump chance", 100.0, 0.0, 100.0, 1.0));
    private final BooleanSetting requireSprintingJump = addSetting(
            new BooleanSetting("Sprinting", true));

    private volatile int localEntityId = -1;
    private volatile boolean airborne;
    private volatile boolean forward;
    private volatile boolean mousePressed;
    private volatile boolean weapon;
    private volatile boolean target;
    private volatile boolean sprinting;
    private volatile boolean onGround;
    private volatile boolean requireForwardCached;
    private volatile boolean requireMouseCached;
    private volatile boolean requireWeaponCached;
    private volatile boolean requireTargetCached;
    private volatile boolean sprintRequiredCached;
    private volatile boolean allowDoubleCached;
    private volatile String modeCached = "Regular";
    private volatile String verticalCached = "Never";
    private volatile double chanceCached = 100.0;
    private volatile double reduceToCached = 35.0;
    private volatile double jumpChanceCached = 100.0;
    private volatile long delayCached;
    private volatile int jumpPendingTicks;

    public VelocityModule(ModuleSource source) {
        super("Velocity", "Controls incoming player knockback at packet level.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        localEntityId = -1;
        jumpPendingTicks = 0;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        localEntityId = -1;
        jumpPendingTicks = 0;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            localEntityId = -1;
            jumpPendingTicks = 0;
            return;
        }
        localEntityId = mc.thePlayer.getEntityId();
        airborne = !mc.thePlayer.onGround;
        onGround = mc.thePlayer.onGround;
        forward = mc.gameSettings.keyBindForward.isKeyDown();
        mousePressed = Mouse.isButtonDown(0);
        weapon = isWeapon(mc.thePlayer.getHeldItem());
        sprinting = mc.thePlayer.isSprinting();
        target = isLookingAtPlayer(mc);
        requireForwardCached = requireForward.getValue();
        requireMouseCached = requireMouse.getValue();
        requireWeaponCached = requireWeapon.getValue();
        requireTargetCached = requireTarget.getValue();
        sprintRequiredCached = requireSprintingJump.getValue();
        allowDoubleCached = reduceMultiple.getValue();
        modeCached = mode.getValue();
        verticalCached = ignoreVertical.getValue();
        chanceCached = chance.getValue();
        reduceToCached = reduceTo.getValue();
        jumpChanceCached = jumpChance.getValue();
        delayCached = (long) (reduceDelay.getValue() * 50.0);
        if (jumpPendingTicks > 0) {
            if (mc.thePlayer.onGround) mc.thePlayer.jump();
            jumpPendingTicks = 0;
        }
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S12PacketEntityVelocity)) return;
        S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.packet;
        int entityId = localEntityId;
        if (entityId < 0 || packet.getEntityID() != entityId) return;
        if (requireForwardCached && !forward) return;
        if (requireMouseCached && !mousePressed) return;
        if (requireWeaponCached && !weapon) return;
        if (requireTargetCached && !target) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        if ("Regular".equals(modeCached)) {
            if (random.nextDouble(100.0) >= chanceCached) return;
            double horizontal = reduceToCached / 100.0D;
            int x = (int) Math.round(packet.getMotionX() * horizontal);
            int z = (int) Math.round(packet.getMotionZ() * horizontal);
            event.setPacket(new S12PacketEntityVelocity(entityId, x,
                    packet.getMotionY(), z));
            if (delayCached > 0L) event.setDelayMillis(delayCached);
            return;
        }

        if ("Jump".equals(modeCached)) {
            if ((!sprintRequiredCached || sprinting)
                    && random.nextDouble(100.0) < jumpChanceCached && onGround) {
                jumpPendingTicks = 1;
            }
            return;
        }

        if ("Reduce".equals(modeCached)) {
            double horizontal = reduceToCached / 100.0D;
            int x = (int) Math.round(packet.getMotionX() * horizontal);
            int z = (int) Math.round(packet.getMotionZ() * horizontal);
            if (allowDoubleCached) {
                x = (int) Math.round(x * horizontal);
                z = (int) Math.round(z * horizontal);
            }
            event.setPacket(new S12PacketEntityVelocity(entityId, x,
                    packet.getMotionY(), z));
            return;
        }

        if ("Ignore".equals(modeCached)) {
            boolean zeroVertical = "Always".equals(verticalCached)
                    || ("Only in air".equals(verticalCached) && airborne);
            int y = zeroVertical ? 0 : packet.getMotionY();
            event.setPacket(new S12PacketEntityVelocity(entityId, 0, y, 0));
        }
    }

    private boolean isLookingAtPlayer(Minecraft mc) {
        // Treat FOV as the full cone angle, rather than requiring the exact
        // crosshair ray to hit an entity. This makes the setting useful for
        // nearby targets inside the player's view while avoiding angle-wrap bugs.
        double halfAngle = Math.toRadians(fov.getValue() * 0.5D);
        double minimumDot = Math.cos(halfAngle);
        net.minecraft.util.Vec3 look = mc.thePlayer.getLookVec();
        double lookLength = Math.sqrt(look.xCoord * look.xCoord
                + look.yCoord * look.yCoord + look.zCoord * look.zCoord);
        if (lookLength < 1.0E-6D) return false;

        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer candidate = (EntityPlayer) object;
            if (candidate == mc.thePlayer || !candidate.isEntityAlive()
                    || TargetFilters.isFriend(candidate.getName())
                    || TargetFilters.isTeammate(candidate) || TargetFilters.isBot(candidate)
                    || (TargetFilters.ignoreInvisible && candidate.isInvisible())
                    || mc.thePlayer.getDistanceToEntity(candidate) > 12.0D) continue;

            double dx = candidate.posX - mc.thePlayer.posX;
            double dy = candidate.posY + candidate.getEyeHeight()
                    - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
            double dz = candidate.posZ - mc.thePlayer.posZ;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length < 1.0E-6D) continue;
            double dot = (look.xCoord * dx + look.yCoord * dy + look.zCoord * dz)
                    / (lookLength * length);
            if (dot >= minimumDot) return true;
        }
        return false;
    }

    private boolean isWeapon(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSword
                || stack.getItem() instanceof ItemAxe || stack.getItem() instanceof ItemBow);
    }
}
