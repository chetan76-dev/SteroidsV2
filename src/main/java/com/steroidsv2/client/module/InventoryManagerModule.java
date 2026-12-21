package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/**
 * Fills empty hotbar slots from the player's own inventory while the inventory
 * screen is open. It never moves items in containers or swaps occupied slots.
 */
public final class InventoryManagerModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Move delay (ticks)", 3.0, 1.0, 20.0, 1.0));
    private int ticks;

    public InventoryManagerModule(ModuleSource source) {
        super("Inventory Manager", "Refills empty hotbar slots with useful items from your inventory.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() { ticks = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null
                || !(mc.currentScreen instanceof net.minecraft.client.gui.inventory.GuiInventory)
                || mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer
                || mc.thePlayer.inventory.getItemStack() != null) {
            ticks = 0;
            return;
        }
        if (++ticks < delay.getValue().intValue()) return;
        ticks = 0;

        for (int hotbar = 0; hotbar < 9; hotbar++) {
            if (mc.thePlayer.inventory.getStackInSlot(hotbar) != null) continue;
            int wanted = findBestSource(mc.thePlayer.inventoryContainer, hotbar);
            if (wanted >= 0) {
                Container inventory = mc.thePlayer.inventoryContainer;
                mc.playerController.windowClick(inventory.windowId, wanted, hotbar, 2, mc.thePlayer);
                return;
            }
        }
    }

    private int findBestSource(Container inventory, int hotbarSlot) {
        int bestSlot = -1;
        int bestScore = 0;
        for (int slot = 9; slot <= 35; slot++) {
            if (slot >= inventory.inventorySlots.size()) break;
            ItemStack stack = inventory.getSlot(slot).getStack();
            if (stack == null) continue;
            int score = score(stack, hotbarSlot);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private int score(ItemStack stack, int hotbarSlot) {
        if (hotbarSlot == 0 && stack.getItem() instanceof ItemSword) return 100;
        if (hotbarSlot == 1 && stack.getItem() instanceof ItemTool) return 90;
        if (hotbarSlot >= 2 && hotbarSlot <= 5 && stack.getItem() instanceof ItemBlock) return 80;
        if (hotbarSlot == 6 && stack.getItem() instanceof ItemFood) return 70;
        if (stack.getItem() instanceof ItemSword) return 40;
        if (stack.getItem() instanceof ItemTool) return 30;
        if (stack.getItem() instanceof ItemBlock) return 20;
        if (stack.getItem() instanceof ItemFood) return 10;
        return 0;
    }
}
