package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public final class SilentLavaModule extends ClientModule {
    public SilentLavaModule() {
        super("SilentLava", "Places lava from the hotbar and restores your selected slot.",
                ModuleCategory.WORLD, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        int previous = mc.thePlayer.inventory.currentItem;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || stack.getItem() != Items.lava_bucket) continue;
            mc.thePlayer.inventory.currentItem = slot;
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
            mc.thePlayer.inventory.currentItem = previous;
            return;
        }
    }
}
