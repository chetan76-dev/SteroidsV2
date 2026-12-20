package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import java.lang.reflect.Field;

public final class NoPlaceDelayModule extends ClientModule {
    private static Field delayField;

    public NoPlaceDelayModule(ModuleSource source) {
        super("No Place Delay", "Removes the delay between right-click placement actions.",
                ModuleCategory.WORLD, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || !Mouse.isButtonDown(1)) return;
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
