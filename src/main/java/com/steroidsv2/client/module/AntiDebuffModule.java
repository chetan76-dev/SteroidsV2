package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;

public final class AntiDebuffModule extends ClientModule {
    private final BooleanSetting removeSlowness = addSetting(new BooleanSetting("Remove slowness", true));
    private final BooleanSetting removeWeakness = addSetting(new BooleanSetting("Remove weakness", true));
    private final BooleanSetting removePoison = addSetting(new BooleanSetting("Remove poison", true));
    private final BooleanSetting removeWither = addSetting(new BooleanSetting("Remove wither", true));
    private final BooleanSetting removeHunger = addSetting(new BooleanSetting("Remove hunger", true));
    private final BooleanSetting removeMiningFatigue = addSetting(new BooleanSetting("Remove mining fatigue", true));

    public AntiDebuffModule(ModuleSource source) {
        super("Anti Debuff", "Clears selected negative potion effects locally.",
                ModuleCategory.RENDER, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (removeSlowness.getValue()) mc.thePlayer.removePotionEffect(Potion.moveSlowdown.id);
        if (removeWeakness.getValue()) mc.thePlayer.removePotionEffect(Potion.weakness.id);
        if (removePoison.getValue()) mc.thePlayer.removePotionEffect(Potion.poison.id);
        if (removeWither.getValue()) mc.thePlayer.removePotionEffect(Potion.wither.id);
        if (removeHunger.getValue()) mc.thePlayer.removePotionEffect(Potion.hunger.id);
        if (removeMiningFatigue.getValue()) mc.thePlayer.removePotionEffect(Potion.digSlowdown.id);
    }
}
