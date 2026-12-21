package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public final class ClutchModule extends ClientModule {
    public ClutchModule(ModuleSource source) {
        this("Clutch", source);
    }

    public ClutchModule(String name, ModuleSource source) {
        super(name, "Uses a water bucket from the hotbar when its action bind is pressed.",
                ModuleCategory.WORLD, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.onGround) return;
        int previous = mc.thePlayer.inventory.currentItem;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || stack.getItem() != Items.water_bucket) continue;
            mc.thePlayer.inventory.currentItem = slot;
            try {
                // Synchronize the temporary hotbar selection before sending the use packet.
                mc.playerController.updateController();
                mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
            } finally {
                mc.thePlayer.inventory.currentItem = previous;
                mc.playerController.updateController();
            }
            return;
        }
    }
}
