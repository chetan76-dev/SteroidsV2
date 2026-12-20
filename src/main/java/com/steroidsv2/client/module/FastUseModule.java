package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;

/** Removes the client-side right-click use cooldown while requested. */
public final class FastUseModule extends ClientModule {
    private final BooleanSetting requireRightMouse = addSetting(
            new BooleanSetting("Require right mouse", true));
    private final BooleanSetting onlyWhileUsing = addSetting(
            new BooleanSetting("Only while using item", false));

    public FastUseModule(ModuleSource source) {
        super("Fast Use", "Reduces the delay between item-use actions.",
                ModuleCategory.PLAYER, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        boolean mouse = !requireRightMouse.getValue() || Mouse.isButtonDown(1);
        boolean using = !onlyWhileUsing.getValue() || mc.thePlayer.isUsingItem();
        if (mouse && using) mc.rightClickDelayTimer = 0;
    }
}
