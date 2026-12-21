package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.block.Block;

public final class AutoToolModule extends ClientModule {
    private final BooleanSetting restoreSlot = addSetting(
            new BooleanSetting("Restore previous slot", true));
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private boolean manualOverride;
    private int selectedPlayerId = -1;

    public AutoToolModule(ModuleSource source) {
        super("Auto Tool", "Selects the strongest hotbar tool for the block being mined.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onDisable() { restore(); manualOverride = false; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || !KeyBindingState.isPressed(mc.gameSettings.keyBindAttack) || mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            restore();
            manualOverride = false;
            return;
        }
        if (manualOverride) return;
        if (selectedSlot >= 0 && mc.thePlayer.inventory.currentItem != selectedSlot) {
            // Respect the player's choice until this mining action ends.
            selectedSlot = -1;
            previousSlot = -1;
            selectedPlayerId = -1;
            manualOverride = true;
            return;
        }
        Block block = mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock();
        int bestSlot = mc.thePlayer.inventory.currentItem;
        float bestStrength = -1.0F;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null) continue;
            float strength = stack.getStrVsBlock(block);
            if (strength > bestStrength) {
                bestStrength = strength;
                bestSlot = slot;
            }
        }
        if (bestSlot != mc.thePlayer.inventory.currentItem) {
            if (selectedSlot < 0) {
                previousSlot = mc.thePlayer.inventory.currentItem;
                selectedPlayerId = mc.thePlayer.getEntityId();
            }
            selectedSlot = bestSlot;
            mc.thePlayer.inventory.currentItem = bestSlot;
            mc.playerController.updateController();
        }
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (selectedSlot >= 0 && mc.thePlayer != null
                && mc.thePlayer.getEntityId() == selectedPlayerId && restoreSlot.getValue()
                && mc.thePlayer.inventory.currentItem == selectedSlot && previousSlot >= 0) {
            mc.thePlayer.inventory.currentItem = previousSlot;
            mc.playerController.updateController();
        }
        selectedSlot = -1;
        previousSlot = -1;
        selectedPlayerId = -1;
    }
}
