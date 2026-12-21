package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.MovingObjectPosition;
import com.steroidsv2.client.setting.NumberSetting;

public final class AutoWeaponModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1));
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private boolean manualOverride;

    public AutoWeaponModule(ModuleSource source) {
        super("Auto Weapon", "Selects the strongest sword while targeting an entity.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onDisable() { restore(); }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                || !(mc.objectMouseOver.entityHit instanceof EntityLivingBase)) {
            restore();
            manualOverride = false;
            return;
        }
        if (selectedSlot >= 0 && mc.thePlayer.inventory.currentItem != selectedSlot) {
            // The user changed slots manually; relinquish control immediately.
            selectedSlot = -1;
            previousSlot = -1;
            manualOverride = true;
            return;
        }
        if (manualOverride) return;
        EntityLivingBase target = (EntityLivingBase) mc.objectMouseOver.entityHit;
        if (target.isDead || target.getHealth() <= 0.0F
                || mc.thePlayer.getDistanceToEntity(target) > range.getValue()) {
            restore();
            return;
        }
        if ((TargetFilters.ignoreInvisible && target.isInvisible())
                || TargetFilters.isFriend(target.getName())) { restore(); return; }
        if (target instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) target;
            if (TargetFilters.isTeammate(player) || TargetFilters.isBot(player)) {
                restore();
                return;
            }
        }
        int bestSlot = -1;
        float bestDamage = -1.0F;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemSword)) continue;
            float damage = ((ItemSword) stack.getItem()).getDamageVsEntity()
                    + EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, stack) * 1.25F;
            if (damage > bestDamage) {
                bestDamage = damage;
                bestSlot = slot;
            }
        }
        if (bestSlot < 0) {
            restore();
            return;
        }
        if (bestSlot != mc.thePlayer.inventory.currentItem) {
            if (selectedSlot < 0) previousSlot = mc.thePlayer.inventory.currentItem;
            selectedSlot = bestSlot;
            mc.thePlayer.inventory.currentItem = bestSlot;
            if (mc.playerController != null) mc.playerController.updateController();
        }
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
    }
}
