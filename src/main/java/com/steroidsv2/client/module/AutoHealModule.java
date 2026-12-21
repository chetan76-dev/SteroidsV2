package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.List;

/**
 * Emergency healing for Minecraft 1.8.9. Prefers splash Instant Health
 * potions, then uses a golden apple when enabled and no instant heal is ready.
 */
public final class AutoHealModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Heal below health", 12.0, 1.0, 19.0, 1.0));
    private final BooleanSetting usePotions = addSetting(
            new BooleanSetting("Use splash heal potions", true));
    private final BooleanSetting useApples = addSetting(
            new BooleanSetting("Use golden apples", true));
    private final BooleanSetting restoreSlot = addSetting(
            new BooleanSetting("Restore previous slot", true));

    private int previousSlot = -1;
    private int selectedSlot = -1;
    private int playerEntityId = -1;
    private int lastAttemptTick = -1000;
    private boolean usingApple;
    private boolean manualOverride;

    public AutoHealModule(ModuleSource source) {
        super("AutoHeal", "Automatically uses emergency healing items at low health.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onDisable() {
        finishCycle(true);
        manualOverride = false;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            finishCycle();
            return;
        }

        if (selectedSlot >= 0) {
            if (mc.thePlayer.getEntityId() != playerEntityId
                    || mc.thePlayer.inventory.currentItem != selectedSlot) {
                // A manual slot change always wins over the module.
                clearCycle();
                manualOverride = true;
                return;
            }
            if (usingApple && mc.thePlayer.isUsingItem()) return;
            finishCycle();
            return;
        }

        if (mc.thePlayer.getHealth() > health.getValue()) {
            manualOverride = false;
            return;
        }
        if (manualOverride || mc.thePlayer.capabilities.isCreativeMode
                || mc.thePlayer.isUsingItem()
                || mc.thePlayer.ticksExisted - lastAttemptTick < 20) return;

        int slot = usePotions.getValue() ? findSplashHealPotion(mc) : -1;
        boolean apple = false;
        if (slot < 0 && useApples.getValue()) {
            slot = findGoldenApple(mc);
            apple = slot >= 0;
        }
        if (slot < 0) return;

        previousSlot = mc.thePlayer.inventory.currentItem;
        selectedSlot = slot;
        playerEntityId = mc.thePlayer.getEntityId();
        mc.thePlayer.inventory.currentItem = slot;
        mc.playerController.updateController();
        lastAttemptTick = mc.thePlayer.ticksExisted;
        usingApple = apple;

        ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
        if (stack == null || !mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) {
            finishCycle();
        } else if (!apple) {
            // Splash potions are thrown immediately; restore on the next tick.
            finishCycle();
        }
    }

    private int findSplashHealPotion(Minecraft mc) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemPotion)) continue;
            if (!ItemPotion.isSplash(stack.getMetadata())) continue;
            List<PotionEffect> effects = ((ItemPotion) stack.getItem()).getEffects(stack);
            if (effects == null) continue;
            for (PotionEffect effect : effects) {
                if (effect.getPotionID() == Potion.heal.id) return slot;
            }
        }
        return -1;
    }

    private int findGoldenApple(Minecraft mc) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack != null && stack.getItem() instanceof ItemAppleGold) return slot;
        }
        return -1;
    }

    private void finishCycle() {
        finishCycle(false);
    }

    private void finishCycle(boolean force) {
        Minecraft mc = Minecraft.getMinecraft();
        if (selectedSlot >= 0 && mc.thePlayer != null
                && mc.thePlayer.getEntityId() == playerEntityId
                && mc.thePlayer.inventory.currentItem == selectedSlot) {
            if (restoreSlot.getValue() && previousSlot >= 0
                    && (force || !usingApple || !mc.thePlayer.isUsingItem())) {
                mc.thePlayer.inventory.currentItem = previousSlot;
                mc.playerController.updateController();
            } else if (!force && usingApple && mc.thePlayer.isUsingItem()) {
                return;
            }
        }
        clearCycle();
    }

    private void clearCycle() {
        previousSlot = -1;
        selectedSlot = -1;
        playerEntityId = -1;
        usingApple = false;
    }
}
