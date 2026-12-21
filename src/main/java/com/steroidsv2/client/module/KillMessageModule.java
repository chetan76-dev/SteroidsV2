package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class KillMessageModule extends ClientModule {
    private final ModeSetting message = addSetting(
            new ModeSetting("Message", "gg", "gg", "gg wp", "nice fight"));
    private int lastTargetId = -1;
    private long lastAttackAt;

    public KillMessageModule(ModuleSource source) {
        super("Kill Message", "Sends a short chat message after a player you hit dies.",
                ModuleCategory.FUN, source);
    }

    @Override public void onEnable() {
        lastTargetId = -1;
        lastAttackAt = 0L;
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        lastTargetId = -1;
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityPlayer)) return;
        lastTargetId = event.target.getEntityId();
        lastAttackAt = System.currentTimeMillis();
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || !(event.entityLiving instanceof EntityPlayer)
                || event.entityLiving.worldObj == null || !event.entityLiving.worldObj.isRemote
                || event.source == null || event.source.getEntity() != mc.thePlayer) return;
        Entity dead = event.entityLiving;
        if (dead.getEntityId() != lastTargetId
                || System.currentTimeMillis() - lastAttackAt > 5000L) return;
        mc.thePlayer.sendChatMessage(message.getValue());
        lastTargetId = -1;
    }
}
