package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;

public final class KillEffectsModule extends ClientModule {
    private final Random random = new Random();

    public KillEffectsModule(ModuleSource source) {
        super("Kill Effects", "Spawns a small particle burst when a player dies nearby.",
                ModuleCategory.FUN, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(event.entityLiving instanceof EntityPlayer)
                || event.entityLiving == mc.thePlayer || mc.theWorld == null
                || event.entityLiving.worldObj == null || !event.entityLiving.worldObj.isRemote) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (mc.thePlayer != null && mc.thePlayer.getDistanceToEntity(player) > 24.0D) return;
        for (int i = 0; i < 24; i++) {
            double x = player.posX + (random.nextDouble() - 0.5D) * 1.2D;
            double y = player.posY + random.nextDouble() * player.height;
            double z = player.posZ + (random.nextDouble() - 0.5D) * 1.2D;
            mc.theWorld.spawnParticle(EnumParticleTypes.CRIT_MAGIC, x, y, z,
                    (random.nextDouble() - 0.5D) * 0.2D,
                    random.nextDouble() * 0.2D,
                    (random.nextDouble() - 0.5D) * 0.2D);
        }
    }
}
