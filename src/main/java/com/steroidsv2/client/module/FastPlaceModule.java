package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;

/** Removes the vanilla right-click placement cooldown while the feature is enabled. */
public final class FastPlaceModule extends ClientModule {
    private final BooleanSetting requireRightMouse = addSetting(
            new BooleanSetting("Require right mouse", true));

    public FastPlaceModule(ModuleSource source) {
        super("Fast Place", "Reduces the delay between block placements.",
                ModuleCategory.WORLD, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!requireRightMouse.getValue() || Mouse.isButtonDown(1)) {
            mc.rightClickDelayTimer = 0;
        }
    }
}
