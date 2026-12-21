package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;

/** Selects a strong sword or axe for the living entity under the crosshair. */
public final class WeaponsModule extends ClientModule {
    private final BooleanSetting preferSword = addSetting(new BooleanSetting("Prefer sword on ties", true));
    private final BooleanSetting restoreSlot = addSetting(new BooleanSetting("Restore previous slot", true));
    private int previousSlot = -1;
    private int selectedSlot = -1;
    private boolean manualOverride;

    public WeaponsModule(ModuleSource source) {
        super("Weapons", "Selects the strongest sword or axe using 1.8.9 item damage values.",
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
            float base;
            boolean sword = stack.getItem() instanceof ItemSword;
            if (sword) {
                base = ((ItemSword) stack.getItem()).getDamageVsEntity();
            } else if (stack.getItem() instanceof ItemAxe) {
                // 1.8.9 ItemAxe exposes no public base-damage getter in stable_20.
                // Use conservative material-tier estimates rather than reflection.
                String itemName = stack.getItem().getUnlocalizedName().toLowerCase(java.util.Locale.ROOT);
                base = itemName.contains("diamond") ? 6.0F
                        : itemName.contains("iron") ? 5.0F
                        : itemName.contains("stone") ? 4.0F
                        : itemName.contains("gold") ? 3.0F : 3.0F;
            } else {
                continue;
            }
            float score = base + getSharpnessBonus(stack);
            if (score > bestScore || (score == bestScore && preferSword.getValue() && sword && !bestIsSword)) {
                bestScore = score;
                bestSlot = slot;
                bestIsSword = sword;
            }
        }

        if (bestSlot < 0) {
            // Do not leave an automatically selected weapon equipped after the
            // inventory no longer contains a valid sword or axe.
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

    private float getSharpnessBonus(ItemStack stack) {
        if (!stack.isItemEnchanted() || stack.getEnchantmentTagList() == null) return 0.0F;
        float bonus = 0.0F;
        for (int i = 0; i < stack.getEnchantmentTagList().tagCount(); i++) {
            net.minecraft.nbt.NBTTagCompound tag = stack.getEnchantmentTagList().getCompoundTagAt(i);
            if (tag.getShort("id") == 16) bonus += 1.0F + 0.5F * tag.getShort("lvl");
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
