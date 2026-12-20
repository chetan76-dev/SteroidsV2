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
import net.minecraft.util.MathHelper;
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
    private final NumberSetting reduceChance = addSetting(
            new NumberSetting("Reduce chance", 100.0, 0.0, 100.0, 1.0));
    private final NumberSetting reduceDelay = addSetting(
            new NumberSetting("Reduce delay (ticks)", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting reduceTo = addSetting(
            new NumberSetting("Reduce to", 35.0, 0.0, 100.0, 1.0));
    private final NumberSetting fov = addSetting(
            new NumberSetting("FOV", 90.0, 0.0, 180.0, 1.0));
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
    private volatile double reduceChanceCached = 100.0;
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
        reduceChanceCached = reduceChance.getValue();
        reduceToCached = reduceTo.getValue();
        jumpChanceCached = jumpChance.getValue();
        delayCached = (long) (reduceDelay.getValue() * 50.0);
        if (jumpPendingTicks > 0) {\n            if (mc.thePlayer.onGround) mc.thePlayer.jump();\n            jumpPendingTicks = 0;\n        }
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
        if (random.nextDouble(100.0) >= chanceCached) return;
        if ("Reduce".equals(modeCached)
                && random.nextDouble(100.0) >= reduceChanceCached) return;

        double horizontal = "Ignore".equals(modeCached) ? 0.0
                : ("Reduce".equals(modeCached) ? reduceToCached / 100.0 : 0.35);
        int x = (int) Math.round(packet.getMotionX() * horizontal);
        int z = (int) Math.round(packet.getMotionZ() * horizontal);
        int y = packet.getMotionY();
        boolean zeroVertical = "Always".equals(verticalCached)
                || ("Only in air".equals(verticalCached) && airborne);
        if (zeroVertical) y = 0;

        if ("Jump".equals(modeCached)) {
            if ((!sprintRequiredCached || sprinting)
                    && random.nextDouble(100.0) < jumpChanceCached && onGround) {
                jumpPendingTicks = 1;
            }
        }
        if (allowDoubleCached && "Reduce".equals(modeCached)) {
            x = (int) Math.round(x * horizontal);
            z = (int) Math.round(z * horizontal);
        }
        event.setPacket(new S12PacketEntityVelocity(entityId, x, y, z));
        if ("Reduce".equals(modeCached) && delayCached > 0L) {
            event.setDelayMillis(delayCached);
        }
    }

    private boolean isLookingAtPlayer(Minecraft mc) {
        if (mc.objectMouseOver == null
                || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)) return false;
        EntityPlayer targetPlayer = (EntityPlayer) mc.objectMouseOver.entityHit;
        if (targetPlayer == mc.thePlayer || !targetPlayer.isEntityAlive()
                || TargetFilters.isFriend(targetPlayer.getName())) return false;
        double dx = targetPlayer.posX - mc.thePlayer.posX;
        double dz = targetPlayer.posZ - mc.thePlayer.posZ;
        double dy = targetPlayer.posY + targetPlayer.getEyeHeight()
                - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) (-Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        float yawDiff = Math.abs(MathHelper.wrapAngleTo180_float(yaw - mc.thePlayer.rotationYaw));
        float pitchDiff = Math.abs(pitch - mc.thePlayer.rotationPitch);
        return Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff) <= fov.getValue();
    }

    private boolean isWeapon(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSword
                || stack.getItem() instanceof ItemAxe || stack.getItem() instanceof ItemBow);
    }
}
