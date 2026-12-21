package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

/**
 * Automatic rod cycle for 1.8.9. A cycle casts, waits, retracts, and restores
 * the previously selected slot only when the user has not changed it.
 */
public final class AutoRodModule extends ClientModule {
    private final BooleanSetting allowThrowables = addSetting(
            new BooleanSetting("Allow snowballs / eggs", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Require weapon in original slot", true));
    private final BooleanSetting restoreSlot = addSetting(
            new BooleanSetting("Restore previous slot", true));
    private final BooleanSetting requireTarget = addSetting(
            new BooleanSetting("Require player target", true));
    private final NumberSetting retractDelay = addSetting(
            new NumberSetting("Retract delay (ticks)", 8.0, 2.0, 20.0, 1.0));
    private final NumberSetting cooldown = addSetting(
            new NumberSetting("Cooldown (ms)", 250.0, 0.0, 1500.0, 25.0));
    private final NumberSetting targetRange = addSetting(
            new NumberSetting("Target range", 6.0, 1.0, 8.0, 0.25));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    private enum State { IDLE, WAIT_RETRACT }
    private State state = State.IDLE;
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private int playerEntityId = -1;
    private int ticksRemaining;
    private long lastCycleAt;
    private boolean wasAttackDown;

    public AutoRodModule(ModuleSource source) {
        this("AutoRod", source);
    }

    public AutoRodModule(String name, ModuleSource source) {
        super(name, "Automatically casts and retracts a rod before restoring your weapon.",
                ModuleCategory.COMBAT, source);
        // The custom AutoRod New entry remains a manually triggered action.
        if (source == ModuleSource.CUSTOM) setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onEnable() {
        resetCycle();
        wasAttackDown = false;
    }

    @Override
    public void onDisable() {
        restoreIfSafe();
        resetCycle();
        wasAttackDown = false;
    }

    @Override
    public void onAction() {
        if (state == State.IDLE) startCycle();
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            if (state != State.IDLE) {
                restoreIfSafe();
                resetCycle();
            }
            wasAttackDown = false;
            return;
        }

        if (state == State.WAIT_RETRACT) {
            if (mc.thePlayer.getEntityId() != playerEntityId
                    || mc.thePlayer.inventory.currentItem != selectedSlot) {
                // A manual slot change takes priority over the automation.
                resetCycle();
                return;
            }
            if (--ticksRemaining <= 0) {
                ItemStack stack = mc.thePlayer.inventory.getStackInSlot(selectedSlot);
                if (stack != null && (stack.getItem() instanceof ItemFishingRod)) {
                    mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
                }
                restoreIfSafe();
                resetCycle();
            }
            return;
        }

        boolean attackDown = Mouse.isButtonDown(0);
        boolean pressed = attackDown && !wasAttackDown;
        wasAttackDown = attackDown;
        if (pressed && (!requireTarget.getValue() || isValidTarget(mc))) {
            startCycle();
        }
    }

    private void startCycle() {
        Minecraft mc = Minecraft.getMinecraft();
        if (state != State.IDLE || mc.thePlayer == null || mc.theWorld == null
                || mc.currentScreen != null || mc.thePlayer.isUsingItem()) return;
        // Apply target validation to both mouse-triggered and keybound action cycles.
        if (requireTarget.getValue() && !isValidTarget(mc)) return;

        long now = System.currentTimeMillis();
        if (now - lastCycleAt < cooldown.getValue().longValue()) return;

        EntityPlayerSP player = mc.thePlayer;
        int itemSlot = findUsableSlot(player);
        if (itemSlot < 0) return;

        int original = player.inventory.currentItem;
        ItemStack originalStack = player.inventory.getStackInSlot(original);
        if (requireWeapon.getValue() && (originalStack == null
                || !(originalStack.getItem() instanceof net.minecraft.item.ItemSword)
                && !(originalStack.getItem() instanceof net.minecraft.item.ItemAxe))) return;

        previousSlot = original;
        selectedSlot = itemSlot;
        playerEntityId = player.getEntityId();
        if (selectedSlot != original) {
            player.inventory.currentItem = selectedSlot;
            mc.playerController.updateController();
        }

        ItemStack stack = player.inventory.getStackInSlot(selectedSlot);
        if (stack == null || !mc.playerController.sendUseItem(player, mc.theWorld, stack)) {
            restoreIfSafe();
            resetCycle();
            return;
        }

        state = State.WAIT_RETRACT;
        ticksRemaining = (int) Math.round(retractDelay.getValue());
        lastCycleAt = now;
    }

    private boolean isValidTarget(Minecraft mc) {
        if (mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)) return false;
        EntityPlayer target = (EntityPlayer) mc.objectMouseOver.entityHit;
        if (target == mc.thePlayer || !target.isEntityAlive() || target.getHealth() <= 0.0F
                || TargetFilters.isFriend(target.getName())
                || (TargetFilters.ignoreInvisible && target.isInvisible())
                || (TargetFilters.ignoreTeams && TargetFilters.isTeammate(target))
                || (TargetFilters.ignoreBots && TargetFilters.isBot(target))) return false;
        return mc.thePlayer.getDistanceToEntity(target) <= targetRange.getValue().floatValue()
                && (!visibleOnly.getValue() || mc.thePlayer.canEntityBeSeen(target));
    }

    private int findUsableSlot(EntityPlayerSP player) {
        int throwable = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (stack == null) continue;
            if (stack.getItem() instanceof ItemFishingRod) return slot;
            if (throwable < 0 && allowThrowables.getValue()
                    && (stack.getItem() instanceof ItemSnowball
                    || stack.getItem() instanceof ItemEgg)) throwable = slot;
        }
        return throwable;
    }

    private void restoreIfSafe() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!restoreSlot.getValue() || mc.thePlayer == null) return;
        if (mc.thePlayer.getEntityId() == playerEntityId
                && selectedSlot >= 0
                && mc.thePlayer.inventory.currentItem == selectedSlot
                && previousSlot >= 0 && previousSlot < 9) {
            mc.thePlayer.inventory.currentItem = previousSlot;
            mc.playerController.updateController();
        }
    }

    private void resetCycle() {
        state = State.IDLE;
        previousSlot = -1;
        selectedSlot = -1;
        playerEntityId = -1;
        ticksRemaining = 0;
    }
}
