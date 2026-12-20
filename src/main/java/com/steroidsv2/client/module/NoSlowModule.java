package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

/** Cancels vanilla's local movement-input reduction while using an item. */
public final class NoSlowModule extends ClientModule {
    public NoSlowModule(ModuleSource source) {
        super("No Slow", "Prevents vanilla item-use movement slowdown.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
    }

    @SubscribeEvent
    public void onInputUpdate(InputUpdateEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event == null || event.getEntityPlayer() != mc.thePlayer
                || mc.thePlayer == null || !mc.thePlayer.isUsingItem()) {
            return;
        }
        // 1.8 applies a 0.2 multiplier after InputUpdateEvent is posted.
        // Pre-compensate here so the later vanilla multiplier restores input.
        event.getMovementInput().moveForward = clamp(event.getMovementInput().moveForward * 5.0F);
        event.getMovementInput().moveStrafe = clamp(event.getMovementInput().moveStrafe * 5.0F);
    }

    private static float clamp(float value) {
        return Math.max(-1.0F, Math.min(1.0F, value));
    }
}
