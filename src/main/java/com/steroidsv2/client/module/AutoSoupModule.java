package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;

public final class AutoSoupModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Heal below health", 14.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private int usingSlot = -1;
    private int usingPlayerId = -1;

    public AutoSoupModule(ModuleSource source) {
        super("Auto Soup", "Uses mushroom stew from the hotbar when health is low.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onDisable() {
        restoreIfOwnedAndFinished(true);
        clearSelection();
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restoreIfOwnedAndFinished(false);
            return;
        }
        if (usingSlot >= 0) {
            if (mc.thePlayer.getEntityId() != usingPlayerId
                    || mc.thePlayer.inventory.currentItem != usingSlot) {
                clearSelection();
                return;
            }
            if (!mc.thePlayer.isUsingItem()) restoreIfOwnedAndFinished(false);
            return;
        }
        if (mc.thePlayer.getHealth() > health.getValue()
                || mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemSoup)) continue;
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
