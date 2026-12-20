package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;

public final class AntiBlindModule extends ClientModule {
    private final BooleanSetting removeBlindness = addSetting(
            new BooleanSetting("Remove blindness", true));
    private final BooleanSetting removeNausea = addSetting(
            new BooleanSetting("Remove nausea", true));

    public AntiBlindModule(ModuleSource source) {
        super("Anti Blind", "Removes blindness and nausea potion effects.",
                ModuleCategory.RENDER, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (removeBlindness.getValue()) mc.thePlayer.removePotionEffect(Potion.blindness.id);
        if (removeNausea.getValue()) mc.thePlayer.removePotionEffect(Potion.confusion.id);
    }
}
