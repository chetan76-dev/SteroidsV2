package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;
import net.minecraft.util.MathHelper;

public final class FreeLookModule extends ClientModule {
    private boolean freeLook;
    private float cameraYaw;
    private float cameraPitch;

    public FreeLookModule(ModuleSource source) {
        super("Free Look", "Moves the camera independently while holding middle mouse.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() {
        freeLook = false;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override public void onDisable() {
        freeLook = false;
        MinecraftForge.EVENT_BUS.unregister(this);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null) {
            freeLook = false;
            return;
        }
        if (Mouse.isButtonDown(2)) {
            if (!freeLook) {
                cameraYaw = mc.thePlayer.rotationYaw;
                cameraPitch = mc.thePlayer.rotationPitch;
            }
            freeLook = true;
        } else {
            freeLook = false;
        }
    }

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (!freeLook || Minecraft.getMinecraft().thePlayer == null) return;
        cameraYaw -= Mouse.getDX() * 0.15F;
        cameraPitch += Mouse.getDY() * 0.15F;
        cameraPitch = MathHelper.clamp_float(cameraPitch, -90.0F, 90.0F);
        event.yaw = cameraYaw;
        event.pitch = cameraPitch;
    }
}
