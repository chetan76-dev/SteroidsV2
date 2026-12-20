package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;

/** One-press fishing-rod cast action; it never toggles an ON/OFF state. */
public final class RodMacroModule extends ClientModule {
    public RodMacroModule() {
        super("RodMacro", "Casts a fishing rod from the hotbar and restores your slot.",
                ModuleCategory.COMBAT, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        int current = mc.thePlayer.inventory.currentItem;
        int rodSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack != null && stack.getItem() instanceof ItemFishingRod) {
                rodSlot = slot;
                break;
            }
        }
        if (rodSlot < 0) return;
        mc.thePlayer.inventory.currentItem = rodSlot;
        ItemStack rod = mc.thePlayer.inventory.getStackInSlot(rodSlot);
        mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, rod);
        mc.thePlayer.inventory.currentItem = current;
    }
}
