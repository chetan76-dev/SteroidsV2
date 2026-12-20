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
import org.lwjgl.input.Mouse;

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
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Holding weapon", false));
    private final BooleanSetting requireNotUsingItem = addSetting(
            new BooleanSetting("Not using item", false));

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
    }

    @Override
    public void onDisable() {
        resetTiming();
    }

    private void resetTiming() {
        nextClickNanos = 0L;
        butterflyFastClick = false;
        exhaustClicksRemaining = 0;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            resetTiming();
            return;
        }

        int attackKey = mc.gameSettings.keyBindAttack.getKeyCode();
        int mouseButton = attackKey == -99 ? 1 : 0;
        if (!Mouse.isButtonDown(mouseButton)) {
            resetTiming();
            return;
        }

        if (!allowBlockBreak.getValue()
                && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }

        if (requireWeapon.getValue() && !isHoldingWeapon(mc.thePlayer.getHeldItem())) {
            return;
        }

        if (requireNotUsingItem.getValue() && mc.thePlayer.isUsingItem()) {
            return;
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
            if (butterflyFastClick) {
                delayMillis = 14.0;
            } else {
                delayMillis = Math.max(14.0, delayMillis - 14.0);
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
