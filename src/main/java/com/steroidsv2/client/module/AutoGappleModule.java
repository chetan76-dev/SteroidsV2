package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemStack;

public final class AutoGappleModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Eat below health", 12.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private int playerEntityId = -1;
    private boolean usingApple;
    private boolean manualOverride;

    public AutoGappleModule(ModuleSource source) {
        super("Auto Gapple", "Automatically eats a golden apple when health is low.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onDisable() {
        // Disabling automation must not leave the player stuck on the apple slot.
        restore(true);
        manualOverride = false;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restore();
            return;
        }
        if (usingApple) {
            // Respect manual hotbar changes instead of fighting the player.
            if (mc.thePlayer.getEntityId() != playerEntityId
                    || mc.thePlayer.inventory.currentItem != selectedSlot) {
                clearCycle();
                manualOverride = true;
            } else if (!mc.thePlayer.isUsingItem()) {
                restore();
            }
            return;
        }
        if (mc.thePlayer.getHealth() > health.getValue()) {
            manualOverride = false;
            return;
        }
        if (manualOverride || mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemAppleGold)) continue;
            previousSlot = mc.thePlayer.inventory.currentItem;
            selectedSlot = slot;
            playerEntityId = mc.thePlayer.getEntityId();
            mc.thePlayer.inventory.currentItem = slot;
            mc.playerController.updateController();
            usingApple = true;
            if (!mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) restore();
            return;
        }
    }

    private void restore() {
        restore(false);
    }

    private void restore(boolean force) {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingApple && mc.thePlayer != null && (force || !mc.thePlayer.isUsingItem())) {
            if (mc.thePlayer.getEntityId() == playerEntityId
                    && mc.thePlayer.inventory.currentItem == selectedSlot
                    && previousSlot >= 0) {
                mc.thePlayer.inventory.currentItem = previousSlot;
                mc.playerController.updateController();
            }
            clearCycle();
        }
    }

    private void clearCycle() {
        previousSlot = -1;
        selectedSlot = -1;
        playerEntityId = -1;
        usingApple = false;
    }
}
