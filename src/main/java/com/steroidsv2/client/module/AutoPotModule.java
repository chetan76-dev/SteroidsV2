package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import java.util.List;

public final class AutoPotModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Use below health", 14.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private int usingSlot = -1;
    private int usingPlayerId = -1;
    private boolean manualOverride;

    public AutoPotModule(ModuleSource source) {
        super("Auto Pot", "Uses a healing or regeneration potion when health is low.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onDisable() {
        restoreIfOwnedAndFinished(true);
        clearSelection();
        manualOverride = false;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restoreIfOwnedAndFinished();
            return;
        }
        if (usingSlot >= 0) {
            if (mc.thePlayer.getEntityId() != usingPlayerId
                    || mc.thePlayer.inventory.currentItem != usingSlot) {
                clearSelection();
                manualOverride = true;
                return;
            }
            if (!mc.thePlayer.isUsingItem()) restoreIfOwnedAndFinished();
            return;
        }
        if (mc.thePlayer.getHealth() > health.getValue()) {
            manualOverride = false;
            return;
        }
        if (manualOverride || mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemPotion)
                    || !ItemPotion.isSplash(stack.getMetadata())) continue;
            List<PotionEffect> effects = ((ItemPotion) stack.getItem()).getEffects(stack);
            if (effects == null) continue;
            boolean healing = false;
            for (PotionEffect effect : effects) {
                if (effect.getPotionID() == Potion.heal.id
                        || effect.getPotionID() == Potion.regeneration.id) {
                    healing = true;
                    break;
                }
            }
            if (!healing) continue;
            previousSlot = mc.thePlayer.inventory.currentItem;
            usingSlot = slot;
            usingPlayerId = mc.thePlayer.getEntityId();
            mc.thePlayer.inventory.currentItem = slot;
            mc.playerController.updateController();
            if (!mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) {
                restoreIfOwnedAndFinished();
            }
            return;
        }
    }

    private void restoreIfOwnedAndFinished() {
        restoreIfOwnedAndFinished(false);
    }

    private void restoreIfOwnedAndFinished(boolean force) {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingSlot < 0) return;
        if (mc.thePlayer == null || mc.thePlayer.getEntityId() != usingPlayerId
                || mc.thePlayer.inventory.currentItem != usingSlot) {
            clearSelection();
            return;
        }
        if (force || !mc.thePlayer.isUsingItem()) {
            if (previousSlot >= 0) {
                mc.thePlayer.inventory.currentItem = previousSlot;
                mc.playerController.updateController();
            }
            clearSelection();
        }
    }

    private void clearSelection() {
        previousSlot = -1;
        usingSlot = -1;
        usingPlayerId = -1;
    }
}
