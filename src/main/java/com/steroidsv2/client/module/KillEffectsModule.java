package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;

public final class KillEffectsModule extends ClientModule {
    private final Random random = new Random();
    private final ModeSetting particle = addSetting(new ModeSetting(
            "Particle", "Magic Crit", "Magic Crit", "Critical", "Heart", "Flame"));
    private final NumberSetting amount = addSetting(new NumberSetting(
            "Amount", 24.0, 4.0, 64.0, 4.0));
    private final NumberSetting range = addSetting(new NumberSetting(
            "Range", 24.0, 4.0, 64.0, 2.0));

    public KillEffectsModule(ModuleSource source) {
        super("Kill Effects", "Spawns a small particle burst when a player dies nearby.",
                ModuleCategory.FUN, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || !(event.entityLiving instanceof EntityPlayer)
                || event.entityLiving == mc.thePlayer || mc.theWorld == null
                || event.entityLiving.worldObj == null || !event.entityLiving.worldObj.isRemote) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (mc.thePlayer.getDistanceToEntity(player) > range.getValue()) return;
        EnumParticleTypes type = "Critical".equals(particle.getValue()) ? EnumParticleTypes.CRIT
                : "Heart".equals(particle.getValue()) ? EnumParticleTypes.HEART
                : "Flame".equals(particle.getValue()) ? EnumParticleTypes.FLAME
                : EnumParticleTypes.CRIT_MAGIC;
        for (int i = 0; i < amount.getValue().intValue(); i++) {
            double x = player.posX + (random.nextDouble() - 0.5D) * 1.2D;
            double y = player.posY + random.nextDouble() * player.height;
            double z = player.posZ + (random.nextDouble() - 0.5D) * 1.2D;
            mc.theWorld.spawnParticle(type, x, y, z,
                    (random.nextDouble() - 0.5D) * 0.2D,
                    random.nextDouble() * 0.2D,
                    (random.nextDouble() - 0.5D) * 0.2D);
        }
    }
}
