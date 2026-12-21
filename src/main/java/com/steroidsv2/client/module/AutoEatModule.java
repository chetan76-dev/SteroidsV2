package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public final class AutoEatModule extends ClientModule {
    private final NumberSetting hunger = addSetting(
            new NumberSetting("Eat below hunger", 14.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private int eatingSlot = -1;
    private int eatingPlayerId = -1;
    private boolean manualOverride;

    public AutoEatModule(ModuleSource source) {
        super("Auto Eat", "Automatically eats food from your hotbar when hungry.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        // Disabling the module ends its managed eating cycle and restores the slot it selected.
        if (eatingSlot >= 0 && mc.thePlayer != null && mc.playerController != null
                && mc.thePlayer.getEntityId() == eatingPlayerId
                && mc.thePlayer.inventory.currentItem == eatingSlot
                && previousSlot >= 0) {
            mc.thePlayer.inventory.currentItem = previousSlot;
            mc.playerController.updateController();
        }
        clearSelection();
        manualOverride = false;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restoreSlot();
            return;
        }
        if (eatingSlot >= 0) {
            if (mc.thePlayer.getEntityId() != eatingPlayerId
                    || mc.thePlayer.inventory.currentItem != eatingSlot) {
                // User changed slots (or changed player); stop managing selection.
                clearSelection();
                manualOverride = true;
                return;
            }
            if (!mc.thePlayer.isUsingItem()) restoreSlot();
            return;
        }
        if (mc.thePlayer.getFoodStats().getFoodLevel() > hunger.getValue()) {
            manualOverride = false;
            return;
        }
        if (manualOverride || mc.thePlayer.isUsingItem()
                || mc.thePlayer.capabilities.isCreativeMode) return;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemFood)) continue;
            previousSlot = mc.thePlayer.inventory.currentItem;
            eatingSlot = slot;
            eatingPlayerId = mc.thePlayer.getEntityId();
            mc.thePlayer.inventory.currentItem = slot;
            mc.playerController.updateController();
            if (!mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) {
                restoreSlot();
            }
            return;
        }
    }

    private void restoreSlot() {
        Minecraft mc = Minecraft.getMinecraft();
        if (eatingSlot < 0) return;
        if (mc.thePlayer == null || mc.thePlayer.getEntityId() != eatingPlayerId
                || mc.thePlayer.inventory.currentItem != eatingSlot) {
            clearSelection();
            return;
        }
        if (!mc.thePlayer.isUsingItem()) {
            if (previousSlot >= 0) {
                mc.thePlayer.inventory.currentItem = previousSlot;
                if (mc.playerController != null) mc.playerController.updateController();
            }
            clearSelection();
        }
    }

    private void clearSelection() {
        eatingSlot = -1;
        previousSlot = -1;
        eatingPlayerId = -1;
    }
}
