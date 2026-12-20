package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public final class SilentBootsModule extends ClientModule {
    public SilentBootsModule() {
        super("Silent Boots", "Quickly equips the best boots found in your inventory.",
                ModuleCategory.PLAYER, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer) return;
        ItemStack equipped = mc.thePlayer.inventory.armorItemInSlot(0);
        int best = equipped != null && equipped.getItem() instanceof ItemArmor
                ? ((ItemArmor) equipped.getItem()).damageReduceAmount : -1;
        int bestSlot = -1;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemArmor)) continue;
            ItemArmor armor = (ItemArmor) stack.getItem();
            if (armor.armorType == 0 && armor.damageReduceAmount > best) {
                best = armor.damageReduceAmount;
                bestSlot = slot;
            }
        }
        if (bestSlot < 0) return;
        int containerSlot = bestSlot < 9 ? bestSlot + 36 : bestSlot;
        int windowId = mc.thePlayer.inventoryContainer.windowId;
        mc.playerController.windowClick(windowId, containerSlot, 0, 0, mc.thePlayer);
        mc.playerController.windowClick(windowId, 8, 0, 0, mc.thePlayer);
        mc.playerController.windowClick(windowId, containerSlot, 0, 0, mc.thePlayer);
    }
}
