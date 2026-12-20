package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;

public final class AutoRodModule extends ClientModule {
    public AutoRodModule(ModuleSource source) {
        this("AutoRod", source);
    }

    public AutoRodModule(String name, ModuleSource source) {
        super(name, "Quickly casts your fishing rod using its action bind.",
                ModuleCategory.COMBAT, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.isUsingItem()) return;
        int previous = mc.thePlayer.inventory.currentItem;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemFishingRod)) continue;
            mc.thePlayer.inventory.currentItem = slot;
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
            mc.thePlayer.inventory.currentItem = previous;
            return;
        }
    }
}
