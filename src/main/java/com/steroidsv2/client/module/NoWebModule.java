package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import java.lang.reflect.Field;

/** Clears the vanilla web-collision flag while the module is active. */
public final class NoWebModule extends ClientModule {
    private static Field webField;

    public NoWebModule(ModuleSource source) {
        super("No Web", "Prevents cobwebs from slowing the player.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        try {
            if (webField == null) {
                try { webField = Entity.class.getDeclaredField("isInWeb"); }
                catch (NoSuchFieldException ignored) {
                    webField = Entity.class.getDeclaredField("field_70134_J");
                }
                webField.setAccessible(true);
            }
            webField.setBoolean(mc.thePlayer, false);
        } catch (ReflectiveOperationException ignored) { }
    }
}
