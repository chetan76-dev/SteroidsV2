package com.steroidsv2.client.module;

import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;
import org.lwjgl.input.Keyboard;

import java.util.concurrent.ThreadLocalRandom;

/** Slinky-documented Auto Block conditions and packet-lag timing port. */
public final class AutoBlockModule extends ClientModule {
    private final NumberSetting maxHoldTime = addSetting(
            new NumberSetting("Maximum hold duration (ms)", 250.0, 50.0, 1000.0, 10.0));
    private final NumberSetting lagChance = addSetting(
            new NumberSetting("Chance", 0.0, 0.0, 100.0, 1.0));
    private final NumberSetting lagDuration = addSetting(
            new NumberSetting("Maximum duration (ms)", 175.0, 0.0, 1000.0, 5.0));
    private final NumberSetting maxHurtTime = addSetting(
            new NumberSetting("Maximum hurt time (ms)", 300.0, 0.0, 500.0, 10.0));
    private final BooleanSetting requireLeftMouse = addSetting(
            new BooleanSetting("Left mouse pressed", true));
    private final BooleanSetting requireRightMouse = addSetting(
            new BooleanSetting("Right mouse pressed", false));
    private final BooleanSetting requireDamage = addSetting(
            new BooleanSetting("Damaged", false));
    private final BooleanSetting fakeBlockAnimation = addSetting(
            new BooleanSetting("Force block animation", false));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 3.1, 2.0, 6.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private final BooleanSetting preventDelayingAttacks = addSetting(
            new BooleanSetting("Prevent delaying attacks", true));
    private final BooleanSetting blockAgainImmediately = addSetting(
            new BooleanSetting("Block again immediately", true));

    private long blockStarted;
    private volatile long pauseUntil;
    private boolean blocking;
    private boolean fakeBlockActive;
    private boolean waitingForTargetReset;
    private volatile boolean attackPressedCached;
    private volatile boolean preventDelayingAttacksCached = true;

    public AutoBlockModule(ModuleSource source) {
        super("Auto Block", "Automatically blocks with a sword during combat.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        pauseUntil = 0L;
        waitingForTargetReset = false;
        attackPressedCached = false;
        preventDelayingAttacksCached = preventDelayingAttacks.getValue();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        releaseBlock();
        blocking = false;
        blockStarted = 0L;
        pauseUntil = 0L;
        waitingForTargetReset = false;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            releaseBlock();
            blocking = false;
            pauseUntil = 0L;
            waitingForTargetReset = false;
            attackPressedCached = false;
            return;
        }

        attackPressedCached = KeyBindingState.isPressed(mc.gameSettings.keyBindAttack);
        preventDelayingAttacksCached = preventDelayingAttacks.getValue();
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) {
            releaseBlock();
            blocking = false;
            return;
        }

        EntityPlayer target = mc.objectMouseOver != null
                && mc.objectMouseOver.entityHit instanceof EntityPlayer
                ? (EntityPlayer) mc.objectMouseOver.entityHit : null;
        boolean inRange = target != null && target != mc.thePlayer
                && target.isEntityAlive()
                && target.getHealth() > 0.0F
                && mc.thePlayer.getDistanceToEntity(target) <= range.getValue()
                && !TargetFilters.isFriend(target.getName())
                && !TargetFilters.isTeammate(target)
                && !TargetFilters.isBot(target)
                && !(TargetFilters.ignoreInvisible && target.isInvisible())
                && (!visibleOnly.getValue() || mc.thePlayer.canEntityBeSeen(target));
        boolean conditions = (!requireLeftMouse.getValue() || attackPressedCached)
                && (!requireRightMouse.getValue() || Mouse.isButtonDown(1))
                && (!requireDamage.getValue()
                    || (mc.thePlayer.hurtTime > 0
                        && mc.thePlayer.hurtTime * 50.0 <= maxHurtTime.getValue()));

        long now = System.nanoTime();
        if (now < pauseUntil) {
            if (preventDelayingAttacks.getValue() && attackPressedCached) {
                pauseUntil = 0L;
            } else {
                releaseBlock();
                blocking = false;
                return;
            }
        } else if (pauseUntil != 0L) {
            pauseUntil = 0L;
            if (!blockAgainImmediately.getValue()) waitingForTargetReset = true;
        }

        if (waitingForTargetReset) {
            if (!inRange) waitingForTargetReset = false;
            else {
                releaseBlock();
                blocking = false;
                return;
            }
        }

        if (!conditions || !inRange) {
            releaseBlock();
            blocking = false;
            return;
        }

        if (!blocking) {
            blockStarted = now;
            blocking = true;
        }

        long heldMs = (now - blockStarted) / 1_000_000L;
        if (heldMs >= maxHoldTime.getValue()) {
            if (ThreadLocalRandom.current().nextDouble(100.0) < lagChance.getValue()) {
                long maximumLagNanos = (long) (lagDuration.getValue() * 1_000_000.0D);
                long actualLagNanos = maximumLagNanos <= 0L ? 0L
                        : ThreadLocalRandom.current().nextLong(maximumLagNanos + 1L);
                pauseUntil = now + actualLagNanos;
                releaseBlock();
                blocking = false;
                return;
            }
            blockStarted = now;
        }

        if (fakeBlockAnimation.getValue()) {
            mc.thePlayer.setItemInUse(held, 72000);
            fakeBlockActive = true;
            setUseKey(false);
        } else {
            releaseFakeAnimation();
            setUseKey(true);
        }
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.OUTBOUND) return;
        if (preventDelayingAttacksCached && attackPressedCached) return;
        long remaining = pauseUntil - System.nanoTime();
        if (remaining > 0L) {
            event.setDelayMillis((remaining + 999_999L) / 1_000_000L);
        }
    }

    private void releaseBlock() {
        // Preserve the user's real use-item input when Auto Block stops.
        setUseKey(isUseKeyPhysicallyDown());
        releaseFakeAnimation();
    }

    private boolean isUseKeyPhysicallyDown() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return false;
        int keyCode = mc.gameSettings.keyBindUseItem.getKeyCode();
        return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100)
                : keyCode != 0 && Keyboard.isKeyDown(keyCode);
    }

    private void releaseFakeAnimation() {
        Minecraft mc = Minecraft.getMinecraft();
        if (fakeBlockActive && mc.thePlayer != null) {
            mc.thePlayer.clearItemInUse();
        }
        fakeBlockActive = false;
    }

    private void setUseKey(boolean down) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), down);
        }
    }
}
