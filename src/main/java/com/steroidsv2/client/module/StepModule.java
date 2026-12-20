package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class StepModule extends ClientModule {
    private final NumberSetting height = addSetting(
            new NumberSetting("Step height", 1.0, 0.6, 2.5, 0.1));
    private float previousHeight = 0.6F;

    public StepModule(ModuleSource source) {
        super("Step", "Allows stepping up blocks without jumping.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override public void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) previousHeight = mc.thePlayer.stepHeight;
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) mc.thePlayer.stepHeight = previousHeight;
    }

    @Override public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) mc.thePlayer.stepHeight = height.getValue().floatValue();
    }
}
