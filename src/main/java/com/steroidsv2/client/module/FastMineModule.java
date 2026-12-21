package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import java.lang.reflect.Field;

/** Removes the vanilla delay between consecutive block-damage updates. */
public final class FastMineModule extends ClientModule {
    private static Field delayField;
    private final BooleanSetting requireLeftMouse = addSetting(
            new BooleanSetting("Require left mouse", true));

    public FastMineModule(ModuleSource source) {
        super("Fast Mine", "Removes the delay between block mining updates.",
                ModuleCategory.WORLD, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.capabilities.isCreativeMode) return;
        if (requireLeftMouse.getValue() && !KeyBindingState.isPressed(mc.gameSettings.keyBindAttack)) return;
        try {
            if (delayField == null) {
                try { delayField = PlayerControllerMP.class.getDeclaredField("blockHitDelay"); }
                catch (NoSuchFieldException ignored) {
                    delayField = PlayerControllerMP.class.getDeclaredField("field_78781_i");
                }
                delayField.setAccessible(true);
            }
            delayField.setInt(mc.playerController, 0);
        } catch (ReflectiveOperationException ignored) { }
    }
}
