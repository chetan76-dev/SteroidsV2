package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

/** Sprint reset scheduled from actual player attacks. */
public final class SprintResetModule extends ClientModule {
    private final ModeSetting mode = addSetting(new ModeSetting(
            "Mode", "WTap", "WTap", "Sneak", "NoStop"));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay after attack", 200.0, 0.0, 500.0, 5.0));
    private final BooleanSetting randomize = addSetting(
            new BooleanSetting("Randomize", true));
    private final BooleanSetting waitForDamage = addSetting(
            new BooleanSetting("Wait for damage", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Holding weapon", false));
    private final NumberSetting duration = addSetting(
            new NumberSetting("Stop duration", 2.0, 1.0, 6.0, 1.0));

    private boolean restoreSprint;
    private boolean sneakHeld;
    private boolean forwardReleased;
    private int forwardKeyCode;
    private long resetAt;
    private long restoreAt;
    private boolean resetPending;
    private EntityLivingBase pendingDamageTarget;
    private long damageWaitDeadline;

    public SprintResetModule(ModuleSource source) {
        super("Sprint Reset", "Resets sprint after attacks to improve knockback.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        resetPending = false;
        pendingDamageTarget = null;
        damageWaitDeadline = 0L;
        sneakHeld = false;
        forwardReleased = false;
        restoreSprint = false;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        resetPending = false;
        pendingDamageTarget = null;
        damageWaitDeadline = 0L;
        releaseSneak();
        restoreForward();
        restoreSprint();
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityPlayer)
                || mc.thePlayer == null || !mc.thePlayer.isSprinting()) return;
        if (requireWeapon.getValue() && !isHoldingWeapon(mc.thePlayer.getHeldItem())) return;

        double delayMs = delay.getValue();
        if (randomize.getValue()) {
            delayMs *= ThreadLocalRandom.current().nextDouble(0.75, 1.26);
        }
        resetAt = System.nanoTime() + (long) (delayMs * 1_000_000.0D);
        pendingDamageTarget = event.target instanceof EntityLivingBase
                ? (EntityLivingBase) event.target : null;
        damageWaitDeadline = System.nanoTime() + 1_000_000_000L;
        resetPending = true;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            resetPending = false;
            pendingDamageTarget = null;
            damageWaitDeadline = 0L;
            releaseSneak();
            restoreForward();
            restoreSprint();
            return;
        }

        long now = System.nanoTime();
        boolean targetDamaged = pendingDamageTarget != null
                && !pendingDamageTarget.isDead && pendingDamageTarget.hurtTime > 0;
        boolean damageWaitExpired = now >= damageWaitDeadline;
        if (resetPending && now >= resetAt
                && (!waitForDamage.getValue() || targetDamaged || damageWaitExpired)) {
            String selectedMode = mode.getValue();
            double stopTicks = duration.getValue();
            if (randomize.getValue()) {
                stopTicks *= ThreadLocalRandom.current().nextDouble(0.75D, 1.26D);
            }
            long stopNanos = (long) (stopTicks * 50_000_000.0D);
            if ("WTap".equals(selectedMode)) {
                forwardKeyCode = mc.gameSettings.keyBindForward.getKeyCode();
                if (mc.gameSettings.keyBindForward.isKeyDown()) {
                    KeyBinding.setKeyBindState(forwardKeyCode, false);
                    forwardReleased = true;
                }
                restoreAt = now + stopNanos;
            } else if ("Sneak".equals(selectedMode)) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
                sneakHeld = true;
                restoreAt = now + stopNanos;
            } else {
                restoreSprint = mc.thePlayer.isSprinting();
                mc.thePlayer.setSprinting(false);
                restoreAt = now + stopNanos;
            }
            resetPending = false;
            pendingDamageTarget = null;
            damageWaitDeadline = 0L;
        }

        if (now >= restoreAt) {
            releaseSneak();
            restoreForward();
            restoreSprint();
        }
    }

    private boolean isHoldingWeapon(ItemStack stack) {
        return stack != null
                && (stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemAxe);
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

    private void restoreForward() {
        if (!forwardReleased) return;
        boolean physicallyDown = forwardKeyCode < 0
                ? Mouse.isButtonDown(forwardKeyCode + 100)
                : forwardKeyCode != 0 && Keyboard.isKeyDown(forwardKeyCode);
        KeyBinding.setKeyBindState(forwardKeyCode, physicallyDown);
        forwardReleased = false;
    }

    private void restoreSprint() {
        Minecraft mc = Minecraft.getMinecraft();
        if (restoreSprint && mc.thePlayer != null && mc.gameSettings != null
                && mc.gameSettings.keyBindForward.isKeyDown()) {
            mc.thePlayer.setSprinting(true);
        }
        restoreSprint = false;
    }
}
