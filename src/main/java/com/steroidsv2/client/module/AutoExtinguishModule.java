package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

public final class AutoExtinguishModule extends ClientModule {
    private int cooldown;
    private int playerEntityId = -1;

    public AutoExtinguishModule(ModuleSource source) {
        super("Auto Extinguish", "Uses a water bucket when burning and aiming at a block.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() {
        cooldown = 0;
        Minecraft mc = Minecraft.getMinecraft();
        playerEntityId = mc.thePlayer == null ? -1 : mc.thePlayer.getEntityId();
    }

    @Override public void onDisable() {
        cooldown = 0;
        playerEntityId = -1;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            playerEntityId = -1;
            cooldown = 0;
            return;
        }
        int currentPlayerId = mc.thePlayer.getEntityId();
        if (currentPlayerId != playerEntityId) {
            playerEntityId = currentPlayerId;
            cooldown = 0;
        }
        if (cooldown > 0) cooldown--;
        if (mc.currentScreen != null || mc.playerController == null
                || !mc.thePlayer.isBurning() || cooldown > 0
                || mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;

        int previous = mc.thePlayer.inventory.currentItem;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || stack.getItem() != Items.water_bucket) continue;
            try {
                if (slot != previous) {
                    mc.thePlayer.inventory.currentItem = slot;
                    mc.playerController.updateController();
                }
                mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
            } finally {
                if (mc.thePlayer != null && mc.thePlayer.getEntityId() == currentPlayerId
                        && slot != previous) {
                    mc.thePlayer.inventory.currentItem = previous;
                    mc.playerController.updateController();
                }
            }
            cooldown = 20;
            return;
        }
    }
}
