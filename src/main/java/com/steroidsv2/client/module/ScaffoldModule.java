package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;

public final class ScaffoldModule extends ClientModule {
    private final BooleanSetting onlyMoving = addSetting(
            new BooleanSetting("Only while moving", true));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Place delay (ticks)", 1.0D, 0.0D, 5.0D, 1.0D));
    private int tickCounter;

    public ScaffoldModule(ModuleSource source) {
        super("Scaffold", "Places hotbar blocks beneath the player while bridging.",
                ModuleCategory.WORLD, source);
    }

    @Override
    public void onDisable() {
        tickCounter = 0;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.isSpectator() || mc.thePlayer.capabilities.isFlying) {
            tickCounter = 0;
            return;
        }
        if (onlyMoving.getValue() && mc.thePlayer.moveForward == 0.0F
                && mc.thePlayer.moveStrafing == 0.0F) {
            tickCounter = 0;
            return;
        }

        int requiredDelay = delay.getValue().intValue();
        if (tickCounter++ < requiredDelay) return;
        tickCounter = 0;

        BlockPos target = new BlockPos(mc.thePlayer.posX,
                mc.thePlayer.getEntityBoundingBox().minY - 0.05D, mc.thePlayer.posZ);
        if (!mc.theWorld.isAirBlock(target)
                && !mc.theWorld.getBlockState(target).getBlock().getMaterial().isReplaceable()) return;

        int previous = mc.thePlayer.inventory.currentItem;
        int blockSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack candidate = mc.thePlayer.inventory.getStackInSlot(slot);
            if (candidate != null && candidate.getItem() instanceof ItemBlock
                    && candidate.stackSize > 0) {
                blockSlot = slot;
                break;
            }
        }
        if (blockSlot < 0) return;

        try {
            mc.thePlayer.inventory.currentItem = blockSlot;
            mc.playerController.updateController();
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(blockSlot);
            for (EnumFacing direction : EnumFacing.values()) {
                if (direction == EnumFacing.UP) continue;
                BlockPos support = target.offset(direction);
                if (mc.theWorld.isAirBlock(support)
                        || mc.theWorld.getBlockState(support).getBlock()
                                .getMaterial().isReplaceable()) continue;
                EnumFacing side = direction.getOpposite();
                Vec3 hit = new Vec3(support.getX() + 0.5D + side.getFrontOffsetX() * 0.5D,
                        support.getY() + 0.5D + side.getFrontOffsetY() * 0.5D,
                        support.getZ() + 0.5D + side.getFrontOffsetZ() * 0.5D);
                if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld,
                        stack, support, side, hit)) {
                    mc.thePlayer.swingItem();
                    break;
                }
            }
        } finally {
            mc.thePlayer.inventory.currentItem = previous;
            mc.playerController.updateController();
        }
    }
}
