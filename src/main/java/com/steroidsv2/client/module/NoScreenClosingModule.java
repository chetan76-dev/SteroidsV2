package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class NoScreenClosingModule extends ClientModule {
    private final BooleanSetting inventoryOnly = addSetting(
            new BooleanSetting("Inventory only", true));

    public NoScreenClosingModule(ModuleSource source) {
        super("No Screen Closing", "Prevents the inventory screen from closing accidentally.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.gui != null || mc.currentScreen == null) return;
        if (!inventoryOnly.getValue() || mc.currentScreen instanceof GuiInventory) {
            event.setCanceled(true);
        }
    }
}
