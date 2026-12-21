package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.BooleanSetting;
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
 * Delays only the local player's inbound velocity packet.
 * Client state is sampled on the client thread and read as cached values by
 * the network thread, avoiding Minecraft world/player access from Netty.
 */
public final class KnockbackDelayModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ms)", 100.0, 0.0, 500.0, 10.0));
    private final NumberSetting chance = addSetting(
            new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0));
    private final NumberSetting range = addSetting(
            new NumberSetting("Target range", 6.0, 1.0, 12.0, 0.25));
    private final BooleanSetting requireAir = addSetting(
            new BooleanSetting("Require air", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Require weapon", false));
    private final BooleanSetting requireMouse = addSetting(
            new BooleanSetting("Require attack pressed", false));
    private final BooleanSetting requireTarget = addSetting(
            new BooleanSetting("Require player target", false));
    private final BooleanSetting requireSprinting = addSetting(
            new BooleanSetting("Require sprinting", false));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    private volatile int localEntityId = -1;
    private volatile boolean airborne;
    private volatile boolean holdingWeapon;
    private volatile boolean attackPressed;
    private volatile boolean validTarget;
    private volatile boolean sprinting;
    private volatile boolean cachedRequireSprinting;
    private volatile boolean cachedRequireAir;
    private volatile boolean cachedRequireWeapon;
    private volatile boolean cachedRequireMouse;
    private volatile boolean cachedRequireTarget;
    private volatile double cachedChance = 100.0;
    private volatile long cachedDelayMillis = 100L;

    public KnockbackDelayModule(ModuleSource source) {
        super("Knockback Delay", "Conditionally delays incoming player velocity packets.",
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
        validTarget = false;
        airborne = false;
        holdingWeapon = false;
        attackPressed = false;
        sprinting = false;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            localEntityId = -1;
            airborne = false;
            holdingWeapon = false;
            attackPressed = false;
            validTarget = false;
            return;
        }

        cachedRequireAir = requireAir.getValue();
        cachedRequireWeapon = requireWeapon.getValue();
        cachedRequireMouse = requireMouse.getValue();
        cachedRequireTarget = requireTarget.getValue();
        cachedRequireSprinting = requireSprinting.getValue();
        cachedChance = chance.getValue();
        cachedDelayMillis = delay.getValue().longValue();
        localEntityId = mc.thePlayer.getEntityId();
        airborne = !mc.thePlayer.onGround;
        holdingWeapon = isWeapon(mc.thePlayer.getHeldItem());
        attackPressed = Mouse.isButtonDown(0);
        sprinting = mc.thePlayer.isSprinting();

        validTarget = false;
        if (mc.objectMouseOver != null
                && mc.objectMouseOver.entityHit instanceof EntityPlayer
                && mc.objectMouseOver.entityHit != mc.thePlayer) {
            EntityPlayer target = (EntityPlayer) mc.objectMouseOver.entityHit;
            validTarget = target.isEntityAlive() && !target.isDead
                    && target.getHealth() > 0.0F
                    && !TargetFilters.isFriend(target.getName())
                    && !TargetFilters.isTeammate(target)
                    && !TargetFilters.isBot(target)
                    && (!TargetFilters.ignoreInvisible || !target.isInvisible())
                    && (!visibleOnly.getValue() || mc.thePlayer.canEntityBeSeen(target))
                    && mc.thePlayer.getDistanceToEntity(target) <= range.getValue();
        }
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.INBOUND
                || !(event.packet instanceof S12PacketEntityVelocity)) return;
        S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.packet;
        int playerId = localEntityId;
        if (playerId < 0 || packet.getEntityID() != playerId) return;
        if (cachedRequireAir && !airborne) return;
        if (cachedRequireWeapon && !holdingWeapon) return;
        if (cachedRequireMouse && !attackPressed) return;
        if (cachedRequireTarget && !validTarget) return;
        if (cachedRequireSprinting && !sprinting) return;
        if (ThreadLocalRandom.current().nextDouble(100.0) >= cachedChance) return;
        event.setDelayMillis(cachedDelayMillis);
    }

    private boolean isWeapon(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSword
                || stack.getItem() instanceof ItemAxe
                || stack.getItem() instanceof ItemBow);
    }
}
