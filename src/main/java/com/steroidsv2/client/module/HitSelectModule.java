package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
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
        pendingTarget = null;
        pendingTicks = 0;
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        pendingTarget = null;
        pendingTicks = 0;
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityLivingBase)) return;
        EntityLivingBase target = (EntityLivingBase) event.target;
        if (target.isDead || target.getHealth() <= 0.0F
                || mc.thePlayer.getDistanceToEntity(target) > range.getValue()
                || (target instanceof net.minecraft.entity.player.EntityPlayer
                    && (TargetFilters.isFriend(target.getName())
                        || (TargetFilters.ignoreInvisible && target.isInvisible())
                        || (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(
                                (net.minecraft.entity.player.EntityPlayer) target))
                        || (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                            || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null))))
                || (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(target))) return;
        if (target.hurtTime <= hurtTime.getValue()) return;

        // Keep the first buffered swing. Repeated clicks while waiting must not
        // continually replace the target and extend the wait window.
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
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || pendingTarget.isDead || pendingTarget.getHealth() <= 0.0F
                || mc.theWorld.getEntityByID(pendingTarget.getEntityId()) != pendingTarget
                || mc.thePlayer.getDistanceToEntity(pendingTarget) > range.getValue()
                || ++pendingTicks > 20) {
            pendingTarget = null;
            pendingTicks = 0;
            return;
        }
        if (pendingTarget.hurtTime <= hurtTime.getValue()) {
            Entity target = pendingTarget;
            pendingTarget = null;
            pendingTicks = 0;
            mc.playerController.attackEntity(mc.thePlayer, target);
            mc.thePlayer.swingItem();
        }
    }
}
