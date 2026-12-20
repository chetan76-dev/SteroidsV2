package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;

public final class AutoSoupModule extends ClientModule {
    private final NumberSetting health = addSetting(
            new NumberSetting("Heal below health", 14.0, 1.0, 20.0, 1.0));
    private int previousSlot = -1;
    private boolean usingSoup;

    public AutoSoupModule(ModuleSource source) {
        super("Auto Soup", "Uses mushroom stew from the hotbar when health is low.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingSoup) {
            if (mc.thePlayer != null && previousSlot >= 0) {
                mc.thePlayer.inventory.currentItem = previousSlot;
            }
            previousSlot = -1;
            usingSoup = false;
        }
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restore();
            return;
        }
        if (usingSoup) {
            if (!mc.thePlayer.isUsingItem()) restore();
            return;
        }
        if (mc.thePlayer.getHealth() > health.getValue()
                || mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemSoup)) continue;
            previousSlot = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = slot;
            usingSoup = true;
            if (!mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack)) restore();
            return;
        }
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (usingSoup && mc.thePlayer != null && !mc.thePlayer.isUsingItem()) {
            if (previousSlot >= 0) mc.thePlayer.inventory.currentItem = previousSlot;
            previousSlot = -1;
            usingSoup = false;
        }
    }
}
