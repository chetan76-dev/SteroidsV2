package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import org.lwjgl.input.Mouse;

public final class AugustusAutoBlockModule extends ClientModule {
    private final BooleanSetting whileAttacking = addSetting(
            new BooleanSetting("Block while attacking", true));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private boolean ownsBlockUse;

    public AugustusAutoBlockModule(ModuleSource source) {
        super("Auto Block", "Automatically blocks with a sword during nearby combat.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onDisable() {
        releaseOwnedBlock();
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            releaseOwnedBlock();
            return;
        }
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) {
            releaseOwnedBlock();
            return;
        }
        boolean nearby = false;
        for (Object object : mc.theWorld.playerEntities) {
            if (object instanceof net.minecraft.entity.player.EntityPlayer
                    && object != mc.thePlayer) {
                net.minecraft.entity.player.EntityPlayer target =
                        (net.minecraft.entity.player.EntityPlayer) object;
                if (!target.isEntityAlive() || target.getHealth() <= 0.0F
                        || mc.thePlayer.getDistanceToEntity(target) > range.getValue()
                        || TargetFilters.isFriend(target.getName())
                        || TargetFilters.isTeammate(target)
                        || TargetFilters.isBot(target)
                        || (TargetFilters.ignoreInvisible && target.isInvisible())
                        || (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(target))) {
                    continue;
                }
                nearby = true;
                break;
            }
        }
        boolean wantsBlock = Mouse.isButtonDown(1)
                || (whileAttacking.getValue() && Mouse.isButtonDown(0));
        if (nearby && wantsBlock) {
            mc.thePlayer.setItemInUse(held, 72000);
            ownsBlockUse = true;
        } else {
            releaseOwnedBlock();
        }
    }

    private void releaseOwnedBlock() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!ownsBlockUse) return;
        // Preserve a right-click use action that the player is still holding.
        if (mc.thePlayer != null && !Mouse.isButtonDown(1)) {
            mc.thePlayer.clearItemInUse();
        }
        ownsBlockUse = false;
    }
}
