package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class JesusModule extends ClientModule {
    private final ModeSetting mode = addSetting(
            new ModeSetting("Mode", "Float", "Float", "Dolphin", "Jump"));
    private final NumberSetting jumpMotion = addSetting(
            new NumberSetting("Jump motion", 0.6, 0.1, 1.5, 0.05));

    public JesusModule(ModuleSource source) {
        super("Jesus", "Provides configurable movement on water and lava.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!mc.thePlayer.isInWater() && !mc.thePlayer.isInLava()) return;
        if (mc.gameSettings.keyBindSneak.isKeyDown()) return;
        if ("Jump".equals(mode.getValue())) {
            mc.thePlayer.motionY = jumpMotion.getValue();
        } else if ("Dolphin".equals(mode.getValue())) {
            if (mc.thePlayer.motionY < 0.0D) mc.thePlayer.motionY = 0.0D;
            if (mc.gameSettings.keyBindJump.isKeyDown()) mc.thePlayer.motionY = 0.3D;
        } else if (!mc.gameSettings.keyBindJump.isKeyDown()) {
            mc.thePlayer.motionY = 0.0D;
        }
    }
}
