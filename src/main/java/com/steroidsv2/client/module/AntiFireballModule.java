package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

public final class AntiFireballModule extends ClientModule {
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 5.0, 1.0, 8.0, 0.25));
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 2.0, 0.0, 10.0, 1.0));
    private final BooleanSetting requireClick = addSetting(
            new BooleanSetting("Require left click", false));
    private int cooldown;

    public AntiFireballModule(ModuleSource source) {
        super("Anti Fireball", "Automatically hits fireballs aimed at you.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { cooldown = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (cooldown > 0) cooldown--;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                || !(mc.objectMouseOver.entityHit instanceof EntityFireball)
                || cooldown > 0 || (requireClick.getValue() && !Mouse.isButtonDown(0))) return;
        EntityFireball fireball = (EntityFireball) mc.objectMouseOver.entityHit;
        if (mc.thePlayer.getDistanceToEntity(fireball) > range.getValue()) return;
        mc.playerController.attackEntity(mc.thePlayer, fireball);
        mc.thePlayer.swingItem();
        cooldown = delay.getValue().intValue();
    }
}
