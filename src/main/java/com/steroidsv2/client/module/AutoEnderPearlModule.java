package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;

public final class AutoEnderPearlModule extends ClientModule {
    public AutoEnderPearlModule(ModuleSource source) {
        super("Auto Ender Pearl", "Throws an ender pearl from the hotbar when its action bind is pressed.",
                ModuleCategory.PLAYER, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.isUsingItem() || mc.playerController == null) return;
        int previous = mc.thePlayer.inventory.currentItem;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemEnderPearl)) continue;
            if (slot != previous) {
                mc.thePlayer.inventory.currentItem = slot;
                mc.playerController.updateController();
            }
            try {
                mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
            } finally {
                if (slot != previous) {
                    mc.thePlayer.inventory.currentItem = previous;
                    mc.playerController.updateController();
                }
            }
            return;
        }
    }
}
