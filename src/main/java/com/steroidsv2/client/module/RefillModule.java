package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public final class RefillModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 4.0, 0.0, 40.0, 1.0));
    private int ticks;

    public RefillModule(ModuleSource source) {
        super("Refill", "Moves items from the main inventory into empty hotbar slots.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() { ticks = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer) {
            ticks = 0;
            return;
        }
        ticks++;
        if (ticks < delay.getValue().intValue()) return;
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            if (mc.thePlayer.inventory.getStackInSlot(hotbar) != null) continue;
            for (int slot = 9; slot < 36; slot++) {
                ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
                if (stack == null) continue;
                mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId,
                        slot, hotbar, 2, mc.thePlayer);
                ticks = 0;
                return;
            }
        }
        ticks = 0;
    }
}
