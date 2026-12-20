package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public final class AutoArmorModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 3.0, 0.0, 20.0, 1.0));
    private int ticks;

    public AutoArmorModule(ModuleSource source) {
        super("Auto Armor", "Equips better armor from your inventory automatically.",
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
        if (ticks < delay.getValue().intValue()) return;
        for (int armorType = 0; armorType < 4; armorType++) {
            ItemStack equipped = mc.thePlayer.inventory.armorItemInSlot(armorType);
            int equippedProtection = equipped != null && equipped.getItem() instanceof ItemArmor
                    ? ((ItemArmor) equipped.getItem()).damageReduceAmount : -1;
            int bestSlot = -1;
            int bestProtection = equippedProtection;
            for (int slot = 0; slot < 36; slot++) {
                ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
                if (stack == null || !(stack.getItem() instanceof ItemArmor)) continue;
                ItemArmor armor = (ItemArmor) stack.getItem();
                if (armor.armorType == armorType && armor.damageReduceAmount > bestProtection) {
                    bestProtection = armor.damageReduceAmount;
                    bestSlot = slot;
                }
            }
            if (bestSlot < 0) continue;
            int containerSlot = bestSlot < 9 ? bestSlot + 36 : bestSlot;
            int armorContainerSlot = 5 + (3 - armorType);
            int windowId = mc.thePlayer.inventoryContainer.windowId;
            mc.playerController.windowClick(windowId, containerSlot, 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowId, armorContainerSlot, 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowId, containerSlot, 0, 0, mc.thePlayer);
            ticks = 0;
            return;
        }
        ticks = 0;
    }
}
