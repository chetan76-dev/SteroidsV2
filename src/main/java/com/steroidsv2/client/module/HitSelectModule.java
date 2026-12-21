package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class HitSelectModule extends ClientModule {
    private final NumberSetting hurtTime = addSetting(
            new NumberSetting("Wait until hurt time", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private EntityLivingBase pendingTarget;
    private int pendingTicks;

    public HitSelectModule(ModuleSource source) {
        super("Hit Select", "Delays an attack until the target's hurt window has cleared.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        clearPending();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        clearPending();
    }

    private void clearPending() {
        pendingTarget = null;
        pendingTicks = 0;
    }

    private boolean isValidTarget(Minecraft mc, EntityLivingBase target) {
        if (mc.thePlayer == null || mc.theWorld == null || target == null
                || mc.thePlayer.isDead || mc.thePlayer.getHealth() <= 0.0F
                || target == mc.thePlayer || target.isDead || target.getHealth() <= 0.0F
                || mc.theWorld.getEntityByID(target.getEntityId()) != target
                || mc.thePlayer.getDistanceToEntity(target) > range.getValue()) {
            return false;
        }
        if (target instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) target;
            if (TargetFilters.isFriend(player.getName())
                    || TargetFilters.isTeammate(player)
                    || TargetFilters.isBot(player)
                    || (TargetFilters.ignoreInvisible && player.isInvisible())) {
                return false;
            }
        }
        return !visibleOnly.getValue() || mc.thePlayer.canEntityBeSeen(target);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityLivingBase)) return;
        EntityLivingBase target = (EntityLivingBase) event.target;
        if (!isValidTarget(mc, target) || target.hurtTime <= hurtTime.getValue()) return;

        // Keep the first buffered swing; repeated clicks cannot extend the wait.
        event.setCanceled(true);
        if (pendingTarget == null) {
            pendingTarget = target;
            pendingTicks = 0;
        }
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (pendingTarget == null) return;
        if (mc.currentScreen != null || !isValidTarget(mc, pendingTarget)
                || ++pendingTicks > 20) {
            clearPending();
            return;
        }
        if (pendingTarget.hurtTime <= hurtTime.getValue()) {
            Entity target = pendingTarget;
            clearPending();
            mc.playerController.attackEntity(mc.thePlayer, target);
            mc.thePlayer.swingItem();
        }
    }
}
