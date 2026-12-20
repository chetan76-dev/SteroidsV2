package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class NoMiningTraceModule extends ClientModule {
    public NoMiningTraceModule(ModuleSource source) {
        super("No Mining Trace", "Prevents entity attacks while the player is mining a block.",
                ModuleCategory.WORLD, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer == mc.thePlayer && mc.playerController != null
                && mc.playerController.getIsHittingBlock()) event.setCanceled(true);
    }
}
