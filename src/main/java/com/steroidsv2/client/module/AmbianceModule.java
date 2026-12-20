package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;

public final class AmbianceModule extends ClientModule {
    private final ModeSetting time = addSetting(
            new ModeSetting("Time", "Day", "Day", "Sunset", "Night"));

    public AmbianceModule(ModuleSource source) {
        super("Ambiance", "Changes the local visual world time.",
                ModuleCategory.RENDER, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;
        if ("Sunset".equals(time.getValue())) mc.theWorld.setWorldTime(12500L);
        else if ("Night".equals(time.getValue())) mc.theWorld.setWorldTime(18000L);
        else mc.theWorld.setWorldTime(6000L);
    }
}
