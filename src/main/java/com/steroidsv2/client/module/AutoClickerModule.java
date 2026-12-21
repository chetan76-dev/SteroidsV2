package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Slinky-style Auto Clicker port for the Forge 1.8.9 event model.
 *
 * This is an independent Java implementation; it does not copy the native
 * Slinky-Rework source. Features that require native frame/input hooks are
 * intentionally not represented as completed settings here.
 */
public final class AutoClickerModule extends ClientModule {
    private final NumberSetting targetCps = addSetting(
            new NumberSetting("Target CPS", 12.0, 8.0, 22.0, 0.1));
    private final BooleanSetting randomize = addSetting(
            new BooleanSetting("Randomize", true));
    private final ModeSetting pattern = addSetting(
            new ModeSetting("Click pattern", "Jitter", "Jitter", "Butterfly"));
    private final BooleanSetting simulateExhaust = addSetting(
            new BooleanSetting("Simulate exhaust", true));
    private final BooleanSetting allowBlockBreak = addSetting(
            new BooleanSetting("Allow breaking blocks", false));
    private final BooleanSetting requireLeftMouse = addSetting(
            new BooleanSetting("Require left mouse", true));
    private final BooleanSetting pauseWhileRightMouse = addSetting(
            new BooleanSetting("Pause while right mouse", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Holding weapon", false));
    private final BooleanSetting requireNotUsingItem = addSetting(
            new BooleanSetting("Not using item", false));
    private final BooleanSetting onlyOnTarget = addSetting(
            new BooleanSetting("Only on target", false));
    private final NumberSetting targetRange = addSetting(
            new NumberSetting("Target range", 4.5, 1.0, 8.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    private long nextClickNanos;
    private boolean butterflyFastClick;
    private int exhaustClicksRemaining;

    public AutoClickerModule(ModuleSource source) {
        super("AutoClicker", "Clicks while the attack button is held.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        resetTiming();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        resetTiming();
    }

    private void resetTiming() {
        nextClickNanos = 0L;
        butterflyFastClick = false;
        exhaustClicksRemaining = 0;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            resetTiming();
            return;
        }

        int attackKey = mc.gameSettings.keyBindAttack.getKeyCode();
        if (requireLeftMouse.getValue() && !mc.gameSettings.keyBindAttack.isKeyDown()) {
            resetTiming();
            return;
        }
        if (pauseWhileRightMouse.getValue() && org.lwjgl.input.Mouse.isButtonDown(1)) {
            resetTiming();
            return;
        }

        if (!allowBlockBreak.getValue()
                && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            resetTiming();
            return;
        }

        if (requireWeapon.getValue() && !isHoldingWeapon(mc.thePlayer.getHeldItem())) {
            resetTiming();
            return;
        }

        if (requireNotUsingItem.getValue() && mc.thePlayer.isUsingItem()) {
            resetTiming();
            return;
        }

        if (onlyOnTarget.getValue()) {
            if (mc.objectMouseOver == null
                    || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                    || !(mc.objectMouseOver.entityHit instanceof net.minecraft.entity.EntityLivingBase)) {
                resetTiming();
                return;
            }
            net.minecraft.entity.EntityLivingBase target =
                    (net.minecraft.entity.EntityLivingBase) mc.objectMouseOver.entityHit;
            if (target == mc.thePlayer || !target.isEntityAlive() || target.getHealth() <= 0.0F
                    || mc.thePlayer.getDistanceToEntity(target) > targetRange.getValue()
                    || (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(target))) {
                resetTiming();
                return;
            }
            if (target instanceof net.minecraft.entity.player.EntityPlayer) {
                net.minecraft.entity.player.EntityPlayer player =
                        (net.minecraft.entity.player.EntityPlayer) target;
                if (TargetFilters.isFriend(player.getName())
                        || TargetFilters.isTeammate(player) || TargetFilters.isBot(player)
                        || (TargetFilters.ignoreInvisible && player.isInvisible())) {
                    resetTiming();
                    return;
                }
            }
        }

        long now = System.nanoTime();
        if (now < nextClickNanos) return;

        KeyBinding.onTick(attackKey);
        nextClickNanos = now + calculateDelayNanos();
    }

    private boolean isHoldingWeapon(ItemStack stack) {
        if (stack == null) return false;
        return stack.getItem() instanceof ItemSword
                || stack.getItem() instanceof ItemAxe
                || stack.getItem() instanceof ItemBow;
    }

    private long calculateDelayNanos() {
        double cps = targetCps.getValue();
        ThreadLocalRandom randomSource = ThreadLocalRandom.current();

        if (randomize.getValue()) {
            cps *= randomSource.nextDouble(0.92, 1.081);
        }

        cps = Math.max(1.0, cps);
        double delayMillis = 1000.0 / cps;

        if ("Butterfly".equals(pattern.getValue())) {
            // Alternate a short interval with a compensating interval so the
            // configured CPS remains the long-run average instead of doubling it.
            if (butterflyFastClick) {
                delayMillis = Math.max(14.0, delayMillis * 2.0 - 14.0);
            } else {
                delayMillis = 14.0;
            }
            butterflyFastClick = !butterflyFastClick;
        }

        if (simulateExhaust.getValue()) {
            if (exhaustClicksRemaining == 0 && randomSource.nextDouble() < 0.035) {
                exhaustClicksRemaining = randomSource.nextInt(1, 4);
            }
            if (exhaustClicksRemaining > 0) {
                delayMillis += randomSource.nextDouble(20.0, 41.0);
                exhaustClicksRemaining--;
            }
        }

        return (long) (delayMillis * 1_000_000.0);
    }
}
