package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import java.lang.reflect.Field;

/** Removes the vanilla right-click placement cooldown while enabled. */
public final class FastPlaceModule extends ClientModule {
    private static Field delayField;
    private final BooleanSetting requireRightMouse = addSetting(
            new BooleanSetting("Require right mouse", true));

    public FastPlaceModule(ModuleSource source) {
        super("Fast Place", "Reduces the delay between block placements.",
                ModuleCategory.WORLD, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || mc.thePlayer.capabilities.isFlying) return;
        if (requireRightMouse.getValue() && !KeyBindingState.isPressed(mc.gameSettings.keyBindUseItem)) return;
        setDelay(mc);
    }

    private static void setDelay(Minecraft mc) {
        try {
            if (delayField == null) {
                try { delayField = Minecraft.class.getDeclaredField("rightClickDelayTimer"); }
                catch (NoSuchFieldException ignored) {
                    delayField = Minecraft.class.getDeclaredField("field_71467_ac");
                }
                delayField.setAccessible(true);
            }
            delayField.setInt(mc, 0);
        } catch (ReflectiveOperationException ignored) { }
    }
}
