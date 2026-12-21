package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.item.ItemStack;

public final class ChestStealerModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 2.0, 0.0, 20.0, 1.0));
    private int ticks;

    public ChestStealerModule(ModuleSource source) {
        super("Chest Stealer", "Moves chest contents into your inventory automatically.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() { ticks = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null
                || !(mc.currentScreen instanceof GuiChest)
                || !(mc.thePlayer.openContainer instanceof ContainerChest)
                || mc.thePlayer.inventory.getItemStack() != null) {
            ticks = 0;
            return;
        }
        ContainerChest chest = (ContainerChest) mc.thePlayer.openContainer;
        int size = chest.getLowerChestInventory().getSizeInventory();
        ticks++;
        if (ticks < Math.max(1, delay.getValue().intValue())) return;

        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = chest.getLowerChestInventory().getStackInSlot(slot);
            if (stack == null) continue;
            if (!hasInventorySpace(mc, stack)) {
                ticks = 0;
                return;
            }
            mc.playerController.windowClick(chest.windowId, slot, 0, 1, mc.thePlayer);
            ticks = 0;
            return;
        }
        ticks = 0;
    }

    private boolean hasInventorySpace(Minecraft mc, ItemStack incoming) {
        for (int slot = 0; slot < 36; slot++) {
            ItemStack existing = mc.thePlayer.inventory.getStackInSlot(slot);
            if (existing == null) return true;
            if (incoming.isStackable() && existing.isStackable()
                    && ItemStack.areItemsEqual(existing, incoming)
                    && ItemStack.areItemStackTagsEqual(existing, incoming)
                    && existing.stackSize < existing.getMaxStackSize()) return true;
        }
        return false;
    }
}
