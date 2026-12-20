package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class MoreKBModule extends ClientModule {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Horizontal multiplier", 1.35, 1.0, 2.5, 0.05));
    private int previousHurtTime;

    public MoreKBModule(ModuleSource source) {
        super("More KB", "Amplifies horizontal knockback when damage is received.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { previousHurtTime = 0; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        int hurt = mc.thePlayer.hurtTime;
        if (hurt > 0 && previousHurtTime == 0) {
            mc.thePlayer.motionX *= multiplier.getValue();
            mc.thePlayer.motionZ *= multiplier.getValue();
        }
        previousHurtTime = hurt;
    }
}
