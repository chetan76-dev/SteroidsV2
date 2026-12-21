package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.google.common.collect.Multimap;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;

import java.util.Collection;

/** Selects a strong sword or axe for the living entity under the crosshair. */
public final class WeaponsModule extends ClientModule {
    private final BooleanSetting preferSword = addSetting(new BooleanSetting("Prefer sword on ties", true));
    private final BooleanSetting restoreSlot = addSetting(new BooleanSetting("Restore previous slot", true));
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private boolean manualOverride;

    public WeaponsModule(ModuleSource source) {
        super("Weapons", "Selects the strongest sword or axe using item attack attributes.",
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
            selectedSlot = -1;
            previousSlot = -1;
            manualOverride = true;
            return;
        }
        if (manualOverride) return;
        EntityLivingBase target = (EntityLivingBase) mc.objectMouseOver.entityHit;
        if (target.isDead || target.getHealth() <= 0.0F
                || TargetFilters.isFriend(target.getName())
                || (TargetFilters.ignoreInvisible && target.isInvisible())) {
            restore();
            return;
        }
        if (target instanceof net.minecraft.entity.player.EntityPlayer) {
            net.minecraft.entity.player.EntityPlayer player =
                    (net.minecraft.entity.player.EntityPlayer) target;
            if (TargetFilters.isTeammate(player) || TargetFilters.isBot(player)) {
                restore();
                return;
            }
        }

        int bestSlot = -1;
        float bestScore = -Float.MAX_VALUE;
        boolean bestIsSword = false;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null) continue;
            boolean sword = stack.getItem() instanceof ItemSword;
            if (!sword && !(stack.getItem() instanceof ItemAxe)) continue;
            float base = getAttackDamage(stack);
            if (!Float.isFinite(base)) continue;
            float score = base + getSharpnessBonus(stack);
            if (score > bestScore || (score == bestScore && preferSword.getValue() && sword && !bestIsSword)) {
                bestScore = score;
                bestSlot = slot;
                bestIsSword = sword;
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

    /**
     * Reads the stack's actual attack-damage attribute instead of inferring
     * vanilla material from a localized/unlocalized item name.
     */
    private float getAttackDamage(ItemStack stack) {
        Multimap<String, AttributeModifier> modifiers = stack.getAttributeModifiers();
        Collection<AttributeModifier> damageModifiers =
                modifiers.get(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName());
        return calculateAttackDamage(damageModifiers);
    }

    static float calculateAttackDamage(Collection<AttributeModifier> damageModifiers) {
        if (damageModifiers == null || damageModifiers.isEmpty()) return Float.NaN;

        double additive = 0.0D;
        double baseScaled = 0.0D;
        double multiplier = 1.0D;
        for (AttributeModifier modifier : damageModifiers) {
            if (modifier.getOperation() == 0) {
                additive += modifier.getAmount();
            } else if (modifier.getOperation() == 1) {
                baseScaled += modifier.getAmount();
            } else if (modifier.getOperation() == 2) {
                multiplier *= 1.0D + modifier.getAmount();
            }
        }
        // The player's base attack damage is shared by every candidate, so it
        // cancels for ranking. Apply modifier operations in vanilla order.
        double result = (1.0D + additive) * (1.0D + baseScaled) * multiplier - 1.0D;
        return Double.isNaN(result) || Double.isInfinite(result)
                ? Float.NaN : (float) result;
    }

    private float getSharpnessBonus(ItemStack stack) {
        if (!stack.isItemEnchanted() || stack.getEnchantmentTagList() == null) return 0.0F;
        float bonus = 0.0F;
        for (int i = 0; i < stack.getEnchantmentTagList().tagCount(); i++) {
            net.minecraft.nbt.NBTTagCompound tag = stack.getEnchantmentTagList().getCompoundTagAt(i);
            if (tag.getShort("id") == 16) bonus += 1.25F * tag.getShort("lvl");
        }
        return bonus;
    }

    private void restore() {
        Minecraft mc = Minecraft.getMinecraft();
        if (restoreSlot.getValue() && selectedSlot >= 0 && mc.thePlayer != null
                && mc.thePlayer.inventory.currentItem == selectedSlot && previousSlot >= 0) {
            mc.thePlayer.inventory.currentItem = previousSlot;
            if (mc.playerController != null) mc.playerController.updateController();
        }
        selectedSlot = -1;
        previousSlot = -1;
    }
}
