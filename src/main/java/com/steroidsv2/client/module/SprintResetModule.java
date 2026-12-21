package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import org.lwjgl.input.Mouse;
import org.lwjgl.input.Keyboard;

import java.util.concurrent.ThreadLocalRandom;

/** Sprint reset triggered by a fresh attack click. */
public final class SprintResetModule extends ClientModule {
    private final ModeSetting mode = addSetting(new ModeSetting(
            "Mode", "WTap", "WTap", "Sneak"));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay", 4.0, 0.0, 8.0, 1.0));
    private final BooleanSetting randomize = addSetting(
            new BooleanSetting("Randomize", true));
    private final BooleanSetting waitForDamage = addSetting(
            new BooleanSetting("Damaged", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Holding weapon", false));
    private final NumberSetting duration = addSetting(
            new NumberSetting("Stop duration (ticks)", 2.0, 1.0, 6.0, 1.0));

    private boolean previousAttack;
    private boolean restoreSprint;
    private long resetAt;
    private long restoreAt;
    private boolean resetPending;
    private boolean sneakHeld;

    public SprintResetModule(ModuleSource source) {
        super("Sprint Reset", "Resets sprint around attacks to improve knockback.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        previousAttack = false;
        resetPending = false;
        sneakHeld = false;
    }

    @Override
    public void onDisable() {
        releaseSneak();
        resetPending = false;
        Minecraft mc = Minecraft.getMinecraft();
        if (restoreSprint && mc.thePlayer != null && mc.gameSettings != null
                && mc.gameSettings.keyBindForward.isKeyDown()) {
            mc.thePlayer.setSprinting(true);
        }
        restoreSprint = false;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            previousAttack = false;
            resetPending = false;
            releaseSneak();
            if (restoreSprint && mc.thePlayer != null
                    && mc.gameSettings.keyBindForward.isKeyDown()) {
                mc.thePlayer.setSprinting(true);
            }
            restoreSprint = false;
            return;
        }

        long now = System.nanoTime();
        if (resetPending && now >= resetAt) {
            if ("Sneak".equals(mode.getValue())) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
                sneakHeld = true;
                restoreAt = now + (long) (duration.getValue() * 50_000_000.0);
            } else {
                restoreSprint = mc.thePlayer.isSprinting();
                mc.thePlayer.setSprinting(false);
                restoreAt = now + (long) (duration.getValue() * 50_000_000.0);
            }
            resetPending = false;
        }

        if (sneakHeld && now >= restoreAt) releaseSneak();
        if (restoreSprint && now >= restoreAt) {
            if (mc.gameSettings.keyBindForward.isKeyDown()) mc.thePlayer.setSprinting(true);
            restoreSprint = false;
        }

        boolean attack = Mouse.isButtonDown(0);
        if (attack && !previousAttack && mc.thePlayer.isSprinting()) {
            if (requireWeapon.getValue() && !isHoldingWeapon(mc.thePlayer.getHeldItem())) {
                previousAttack = attack;
                return;
            }
            if (waitForDamage.getValue() && mc.thePlayer.hurtTime <= 0) {
                previousAttack = attack;
                return;
            }
            double delayMs = delay.getValue();
            if (randomize.getValue()) {
                delayMs *= ThreadLocalRandom.current().nextDouble(0.75, 1.26);
            }
            resetAt = now + (long) (delayMs * 1_000_000.0);
            resetPending = true;
        }
        previousAttack = attack;
    }

    private boolean isHoldingWeapon(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemAxe);
    }

    private void releaseSneak() {
        Minecraft mc = Minecraft.getMinecraft();
        if (sneakHeld && mc.gameSettings != null) {
            int keyCode = mc.gameSettings.keyBindSneak.getKeyCode();
            boolean physicallyDown = keyCode < 0
                    ? Mouse.isButtonDown(keyCode + 100)
                    : keyCode != 0 && Keyboard.isKeyDown(keyCode);
            KeyBinding.setKeyBindState(keyCode, physicallyDown);
        }
        sneakHeld = false;
    }
}
