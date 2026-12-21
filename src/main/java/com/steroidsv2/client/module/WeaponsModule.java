package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.MovingObjectPosition;

/** Chooses the highest-damage sword or axe for the entity under the crosshair. */
public final class WeaponsModule extends ClientModule {
    private final BooleanSetting preferSword = addSetting(new BooleanSetting("Prefer sword on ties", true));
    private final BooleanSetting restoreSlot = addSetting(new BooleanSetting("Restore previous slot", true));
    private int previousSlot = -1;
    private int selectedSlot = -1;

    public WeaponsModule(ModuleSource source) {
        super("Weapons", "Selects the strongest sword or axe, including enchantment damage.",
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
            return;
        }
        if (selectedSlot >= 0 && mc.thePlayer.inventory.currentItem != selectedSlot) {
            selectedSlot = -1;
            previousSlot = -1;
            return;
        }
        EntityLivingBase target = (EntityLivingBase) mc.objectMouseOver.entityHit;
        if (target.isDead || target.getHealth() <= 0.0F
                || TargetFilters.isFriend(target.getName())
                || (TargetFilters.ignoreInvisible && target.isInvisible())
                || (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(target))) {
            restore();
            return;
        }

        int bestSlot = -1;
        float bestScore = -Float.MAX_VALUE;
        boolean bestIsSword = false;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null || (!(stack.getItem() instanceof ItemSword)
                    && !(stack.getItem() instanceof ItemAxe))) continue;
            ItemTool tool = stack.getItem() instanceof ItemTool ? (ItemTool) stack.getItem() : null;
            float base = tool == null ? ((ItemSword) stack.getItem()).getDamageVsEntity()
                    : tool.getDamageVsEntity();
            float score = base + EnchantmentHelper.getModifierForCreature(stack, target.getCreatureAttribute());
            boolean sword = stack.getItem() instanceof ItemSword;
            if (score > bestScore || (score == bestScore && preferSword.getValue() && sword && !bestIsSword)) {
                bestScore = score;
                bestSlot = slot;
                bestIsSword = sword;
            }
        }

        if (bestSlot >= 0 && bestSlot != mc.thePlayer.inventory.currentItem) {
            if (selectedSlot < 0) previousSlot = mc.thePlayer.inventory.currentItem;
            selectedSlot = bestSlot;
            mc.thePlayer.inventory.currentItem = bestSlot;
        }
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (restoreSlot.getValue() && selectedSlot >= 0 && mc.thePlayer != null
                && mc.thePlayer.inventory.currentItem == selectedSlot && previousSlot >= 0) {
            mc.thePlayer.inventory.currentItem = previousSlot;
        }
        selectedSlot = -1;
        previousSlot = -1;
    }
}
