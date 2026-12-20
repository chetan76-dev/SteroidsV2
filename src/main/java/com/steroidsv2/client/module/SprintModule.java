package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class SprintModule extends ClientModule {
    private final BooleanSetting requireForward = addSetting(
            new BooleanSetting("Require forward", true));
    private final BooleanSetting requireFood = addSetting(
            new BooleanSetting("Require food", true));

    public SprintModule(ModuleSource source) {
        super("Sprint", "Automatically sprints while moving forward.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (mc.thePlayer.isSneaking() || mc.thePlayer.isCollidedHorizontally) return;
        if (requireForward.getValue() && !mc.gameSettings.keyBindForward.isKeyDown()) return;
        if (requireFood.getValue() && !mc.thePlayer.capabilities.isFlying
                && mc.thePlayer.getFoodStats().getFoodLevel() <= 6) return;
        if (mc.thePlayer.moveForward > 0.0F) mc.thePlayer.setSprinting(true);
    }
}
