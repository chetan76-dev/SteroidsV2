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
        if (!(mc.currentScreen instanceof GuiChest)
                || !(mc.thePlayer.openContainer instanceof ContainerChest)) {
            ticks = 0;
            return;
        }
        ContainerChest chest = (ContainerChest) mc.thePlayer.openContainer;
        int size = chest.getLowerChestInventory().getSizeInventory();
        ticks++;
        if (ticks < delay.getValue().intValue()) return;
        ticks = 0;
        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = chest.getLowerChestInventory().getStackInSlot(slot);
            if (stack != null) {
                mc.playerController.windowClick(chest.windowId, slot, 0, 1, mc.thePlayer);
                return;
            }
        }
    }
}
