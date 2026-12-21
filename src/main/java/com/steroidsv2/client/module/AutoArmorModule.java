package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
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
        if (ticks < Math.max(1, delay.getValue().intValue())) return;

        for (int armorType = 0; armorType < 4; armorType++) {
            ItemStack equipped = mc.thePlayer.inventory.armorItemInSlot(armorType);
            int equippedScore = armorScore(equipped, armorType);
            int bestSlot = -1;
            int bestScore = equippedScore;

            for (int slot = 0; slot < 36; slot++) {
                ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
                if (stack == null || !(stack.getItem() instanceof ItemArmor)) continue;
                if (((ItemArmor) stack.getItem()).armorType != armorType) continue;

                int score = armorScore(stack, armorType);
                if (score > bestScore) {
                    bestScore = score;
                    bestSlot = slot;
                }
            }

            if (bestSlot < 0) continue;
            int containerSlot = bestSlot < 9 ? bestSlot + 36 : bestSlot;
            int armorContainerSlot = 5 + (3 - armorType);
            int windowId = mc.thePlayer.inventoryContainer.windowId;

            // Cursor is known to be empty above; the three clicks safely swap
            // the better piece into the armor slot and return old armor to inventory.
            mc.playerController.windowClick(windowId, containerSlot, 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowId, armorContainerSlot, 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowId, containerSlot, 0, 0, mc.thePlayer);
            ticks = 0;
            return;
        }
        ticks = 0;
    }

    private int armorScore(ItemStack stack, int armorType) {
        if (stack == null || !(stack.getItem() instanceof ItemArmor)) return -1;
        ItemArmor armor = (ItemArmor) stack.getItem();
        if (armor.armorType != armorType) return -1;

        int protection = EnchantmentHelper.getEnchantmentLevel(
                Enchantment.protection.effectId, stack);
        // Base armor remains the primary factor; Protection enchantments break
        // close ties and can make an otherwise equal piece a genuine upgrade.
        int fire = EnchantmentHelper.getEnchantmentLevel(
                1 /* Protection enchantment ID: Fire Protection */, stack);
        int blast = EnchantmentHelper.getEnchantmentLevel(
                3 /* Blast Protection enchantment ID */, stack);
        int projectile = EnchantmentHelper.getEnchantmentLevel(
                4 /* Projectile Protection enchantment ID */, stack);
        return armor.damageReduceAmount * 100 + protection * 5
                + (fire + blast + projectile) * 2;
    }
}
