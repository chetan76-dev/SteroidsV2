package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.MovingObjectPosition;

public final class AntiFireballModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.0, 1.0, 6.0, 0.25));
    private final NumberSetting cooldown = addSetting(
            new NumberSetting("Attack cooldown (ticks)", 4.0, 1.0, 20.0, 1.0));
    private int ticks;

    public AntiFireballModule(ModuleSource source) {
        super("Anti Fireball", "Automatically attacks a fireball directly under your crosshair.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (ticks > 0) ticks--;
        if (ticks > 0 || mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) return;
        if (!(mc.objectMouseOver.entityHit instanceof EntityFireball)) return;
        EntityFireball fireball = (EntityFireball) mc.objectMouseOver.entityHit;
        if (mc.thePlayer.getDistanceToEntity(fireball) > range.getValue()) return;
        mc.playerController.attackEntity(mc.thePlayer, fireball);
        mc.thePlayer.swingItem();
        ticks = cooldown.getValue().intValue();
    }
}
