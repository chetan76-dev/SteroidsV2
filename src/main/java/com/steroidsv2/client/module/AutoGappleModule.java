package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemStack;

public final class AutoGappleModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Eat below health", 12.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private boolean usingApple;

    public AutoGappleModule(ModuleSource source) {
        super("Auto Gapple", "Automatically eats a golden apple when health is low.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingApple) {
            if (mc.thePlayer != null && previousSlot >= 0) {
                mc.thePlayer.inventory.currentItem = previousSlot;
            }
            previousSlot = -1;
            usingApple = false;
        }
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restore();
            return;
        }
        if (usingApple) {
            if (!mc.thePlayer.isUsingItem()) restore();
            return;
        }
        if (mc.thePlayer.getHealth() > health.getValue()
                || mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemAppleGold)) continue;
            previousSlot = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = slot;
            usingApple = true;
            if (!mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) restore();
            return;
        }
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingApple && mc.thePlayer != null && !mc.thePlayer.isUsingItem()) {
            if (previousSlot >= 0) mc.thePlayer.inventory.currentItem = previousSlot;
            previousSlot = -1;
            usingApple = false;
        }
    }
}
