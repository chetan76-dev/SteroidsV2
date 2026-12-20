package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import java.lang.reflect.Field;

/** Clears vanilla's short jump cooldown so jump input can retrigger immediately. */
public final class NoJumpDelayModule extends ClientModule {
    private static Field jumpTicksField;

    public NoJumpDelayModule(ModuleSource source) {
        super("No Jump Delay", "Removes the vanilla delay between jumps.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        try {
            if (jumpTicksField == null) {
                try { jumpTicksField = EntityLivingBase.class.getDeclaredField("jumpTicks"); }
                catch (NoSuchFieldException ignored) {
                    jumpTicksField = EntityLivingBase.class.getDeclaredField("field_70773_bE");
                }
                jumpTicksField.setAccessible(true);
            }
            jumpTicksField.setInt(mc.thePlayer, 0);
        } catch (ReflectiveOperationException ignored) { }
    }
}
