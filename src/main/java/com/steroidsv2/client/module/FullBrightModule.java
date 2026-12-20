
package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class FullBrightModule extends ClientModule {

    private final NumberSetting brightness =
            addSetting(new NumberSetting(
                    "Brightness",
                    100.0,
                    0.0,
                    100.0,
                    5.0
            ));

    private float previousGamma;

    public FullBrightModule() {
        super(
                "FullBright",
                "Adjusts Minecraft brightness.",
                ModuleCategory.RENDER,
                ModuleSource.A
        );
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        previousGamma = mc.gameSettings.gammaSetting;
        applyBrightness();
    }

    @Override
    public void onClientTick() {
        applyBrightness();
    }

    @Override
    public void onDisable() {
        Minecraft.getMinecraft().gameSettings.gammaSetting =
                previousGamma;
    }

    private void applyBrightness() {
        Minecraft.getMinecraft().gameSettings.gammaSetting =
                (float) (brightness.getValue() / 100.0 * 100.0);
    }
}
