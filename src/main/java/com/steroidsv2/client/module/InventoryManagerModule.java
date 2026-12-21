package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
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
    private final BooleanSetting swords = addSetting(
            new BooleanSetting("Move swords", true));
    private final BooleanSetting tools = addSetting(
            new BooleanSetting("Move tools", true));
    private final BooleanSetting blocks = addSetting(
            new BooleanSetting("Move blocks", true));
    private final BooleanSetting food = addSetting(
            new BooleanSetting("Move food", true));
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
        if (stack.getItem() instanceof ItemSword) {
            if (!swords.getValue()) return 0;
            return hotbarSlot == 0 ? 100 : 40;
        }
        if (stack.getItem() instanceof ItemTool) {
            if (!tools.getValue()) return 0;
            return hotbarSlot == 1 ? 90 : 30;
        }
        if (stack.getItem() instanceof ItemBlock) {
            if (!blocks.getValue()) return 0;
            return hotbarSlot >= 2 && hotbarSlot <= 5 ? 80 : 20;
        }
        if (stack.getItem() instanceof ItemFood) {
            if (!food.getValue()) return 0;
            return hotbarSlot == 6 ? 70 : 10;
        }
        return 0;
    }
}
