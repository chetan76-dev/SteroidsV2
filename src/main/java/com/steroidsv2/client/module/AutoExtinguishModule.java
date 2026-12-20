package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

public final class AutoExtinguishModule extends ClientModule {
    private int cooldown;

    public AutoExtinguishModule(ModuleSource source) {
        super("Auto Extinguish", "Uses a water bucket when burning and aiming at a block.",
                ModuleCategory.PLAYER, source);
    }

    @Override public void onEnable() { cooldown = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (cooldown > 0) cooldown--;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || !mc.thePlayer.isBurning() || cooldown > 0 || mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        int previous = mc.thePlayer.inventory.currentItem;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || stack.getItem() != Items.water_bucket) continue;
            mc.thePlayer.inventory.currentItem = slot;
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
            mc.thePlayer.inventory.currentItem = previous;
            cooldown = 20;
            return;
        }
    }
}
