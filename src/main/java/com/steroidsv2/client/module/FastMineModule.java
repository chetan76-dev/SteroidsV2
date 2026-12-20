package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;

/** Removes the vanilla delay between consecutive block-damage updates. */
public final class FastMineModule extends ClientModule {
    private final BooleanSetting requireLeftMouse = addSetting(
            new BooleanSetting("Require left mouse", true));

    public FastMineModule(ModuleSource source) {
        super("Fast Mine", "Removes the delay between block mining updates.",
                ModuleCategory.WORLD, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!requireLeftMouse.getValue() || Mouse.isButtonDown(0)) {
            mc.playerController.blockHitDelay = 0;
        }
    }
}
