package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import java.util.List;

public final class AutoPotModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Use below health", 14.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private boolean usingPotion;

    public AutoPotModule(ModuleSource source) {
        super("Auto Pot", "Uses a healing or regeneration potion when health is low.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingPotion) {
            if (mc.thePlayer != null && previousSlot >= 0) {
                mc.thePlayer.inventory.currentItem = previousSlot;
            }
            previousSlot = -1;
            usingPotion = false;
        }
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restore();
            return;
        }
        if (usingPotion) {
            if (!mc.thePlayer.isUsingItem()) restore();
            return;
        }
        if (mc.thePlayer.getHealth() > health.getValue()
                || mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemPotion)) continue;
            List<PotionEffect> effects = ((ItemPotion) stack.getItem()).getEffects(stack);
            if (effects == null) continue;
            boolean healing = false;
            for (PotionEffect effect : effects) {
                if (effect.getPotionID() == Potion.heal.id
                        || effect.getPotionID() == Potion.regeneration.id) {
                    healing = true;
                    break;
                }
            }
            if (!healing) continue;
            previousSlot = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = slot;
            usingPotion = true;
            if (!mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) restore();
            return;
        }
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingPotion && mc.thePlayer != null && !mc.thePlayer.isUsingItem()) {
            if (previousSlot >= 0) mc.thePlayer.inventory.currentItem = previousSlot;
            previousSlot = -1;
            usingPotion = false;
        }
    }
}
