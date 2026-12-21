package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import java.lang.reflect.Field;

/** Removes the local attack cooldown while the attack button is held. */
public final class NoHitDelayModule extends ClientModule {
    private static Field clickCounterField;

    public NoHitDelayModule(ModuleSource source) {
        super("No Hit Delay", "Clears the client-side delay between consecutive attacks.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null
                || !Mouse.isButtonDown(0)) return;
        try {
            if (clickCounterField == null) {
                try {
                    clickCounterField = Minecraft.class.getDeclaredField("leftClickCounter");
                } catch (NoSuchFieldException ignored) {
                    clickCounterField = Minecraft.class.getDeclaredField("field_71429_W");
                }
                clickCounterField.setAccessible(true);
            }
            clickCounterField.setInt(mc, 0);
        } catch (ReflectiveOperationException ignored) { }
    }
}
