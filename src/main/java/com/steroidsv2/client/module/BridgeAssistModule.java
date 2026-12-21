package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public final class BridgeAssistModule extends ClientModule {
    private final BooleanSetting onlyMoving = addSetting(
            new BooleanSetting("Only while moving", true));
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private boolean manualOverride;
    private int selectedPlayerId = -1;

    public BridgeAssistModule(ModuleSource source) {
        super("Bridge Assist", "Automatically selects a block stack while bridging.",
                ModuleCategory.WORLD, source);
    }

    @Override public void onDisable() { restore(); }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            restore();
            return;
        }
        boolean moving = mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F;
        if (onlyMoving.getValue() && !moving) {
            restore();
            return;
        }
        if (selectedSlot >= 0 && (mc.thePlayer.getEntityId() != selectedPlayerId
                || mc.thePlayer.inventory.currentItem != selectedSlot)) {
            // The player changed slots while Bridge Assist had selected a block.
            // Relinquish control instead of fighting the manual selection.
            selectedSlot = -1;
            previousSlot = -1;
            manualOverride = true;
        }
        if (manualOverride) return;

        ItemStack held = mc.thePlayer.getHeldItem();
        if (held != null && held.getItem() instanceof ItemBlock) return;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemBlock)) continue;
            if (selectedSlot < 0) previousSlot = mc.thePlayer.inventory.currentItem;
            selectedSlot = slot;
            selectedPlayerId = mc.thePlayer.getEntityId();
            mc.thePlayer.inventory.currentItem = slot;
            if (mc.playerController != null) mc.playerController.updateController();
            return;
        }
        restore();
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (selectedSlot >= 0 && mc.thePlayer != null
                && mc.thePlayer.inventory.currentItem == selectedSlot && previousSlot >= 0) {
            mc.thePlayer.inventory.currentItem = previousSlot;
            if (mc.playerController != null) mc.playerController.updateController();
        }
        selectedSlot = -1;
        previousSlot = -1;
        selectedPlayerId = -1;
        manualOverride = false;
    }
}
