package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;

/** Clears the local mining latch when the player initiates an entity attack. */
public final class NoMiningTraceModule extends ClientModule {
    private static Field hittingBlockField;
    private static boolean fieldResolved;

    public NoMiningTraceModule(ModuleSource source) {
        super("No Mining Trace", "Allows entity attacks while a block is being mined.",
                ModuleCategory.WORLD, source);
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
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || mc.playerController == null) return;
        clearMiningLatch(mc.playerController);
    }

    private void clearMiningLatch(PlayerControllerMP controller) {
        if (!fieldResolved) {
            fieldResolved = true;
            try {
                try {
                    hittingBlockField = PlayerControllerMP.class.getDeclaredField("isHittingBlock");
                } catch (NoSuchFieldException ignored) {
                    hittingBlockField = PlayerControllerMP.class.getDeclaredField("field_78778_j");
                }
                hittingBlockField.setAccessible(true);
            } catch (ReflectiveOperationException ignored) {
                hittingBlockField = null;
            }
        }
        if (hittingBlockField == null) return;
        try {
            hittingBlockField.setBoolean(controller, false);
        } catch (IllegalAccessException ignored) {
            // If the mapped field cannot be accessed, leave vanilla behavior intact.
        }
    }
}
