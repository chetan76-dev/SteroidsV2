package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public final class RefillModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 4.0, 0.0, 40.0, 1.0));
    private int ticks;

    public RefillModule(ModuleSource source) {
        super("Refill", "Refills low or empty hotbar stacks from your inventory.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() { ticks = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer
                || mc.thePlayer.inventory.getItemStack() != null) {
            ticks = 0;
            return;
        }
        ticks++;
        if (ticks < Math.max(1, delay.getValue().intValue())) return;
        int window = mc.thePlayer.inventoryContainer.windowId;

        // Prefer replenishing an existing hotbar stack over occupying an empty slot.
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            ItemStack target = mc.thePlayer.inventory.getStackInSlot(hotbar);
            if (target == null || !target.isStackable()
                    || target.stackSize >= target.getMaxStackSize()) continue;
            for (int slot = 9; slot < 36; slot++) {
                ItemStack source = mc.thePlayer.inventory.getStackInSlot(slot);
                if (source == null || !ItemStack.areItemsEqual(target, source)
                        || !ItemStack.areItemStackTagsEqual(target, source)) continue;
                int containerHotbar = 36 + hotbar;
                mc.playerController.windowClick(window, slot, 0, 0, mc.thePlayer);
                mc.playerController.windowClick(window, containerHotbar, 0, 0, mc.thePlayer);
                mc.playerController.windowClick(window, slot, 0, 0, mc.thePlayer);
                ticks = 0;
                return;
            }
        }

        // Only use an empty hotbar slot after all partial stacks were considered.
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            if (mc.thePlayer.inventory.getStackInSlot(hotbar) != null) continue;
            for (int slot = 9; slot < 36; slot++) {
                if (mc.thePlayer.inventory.getStackInSlot(slot) != null) {
                    mc.playerController.windowClick(window, slot, hotbar, 2, mc.thePlayer);
                    ticks = 0;
                    return;
                }
            }
        }
        ticks = 0;
    }
}
