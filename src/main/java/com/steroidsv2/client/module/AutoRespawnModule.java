package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGameOver;

/** Automatically requests respawn after the configured death-screen delay. */
public final class AutoRespawnModule extends ClientModule {
    private final NumberSetting delay = addSetting(
            new NumberSetting("Delay (ticks)", 20.0, 0.0, 200.0, 1.0));
    private int deadTicks;

    public AutoRespawnModule(ModuleSource source) {
        super("Auto Respawn", "Automatically respawns after dying.",
                ModuleCategory.PLAYER, source);
    }

    @Override
    public void onEnable() {
        deadTicks = 0;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            deadTicks = 0;
            return;
        }
        if (!mc.thePlayer.isDead || !(mc.currentScreen instanceof GuiGameOver)) {
            deadTicks = 0;
            return;
        }
        deadTicks++;
        if (deadTicks >= delay.getValue().intValue()) {
            mc.thePlayer.respawnPlayer();
            deadTicks = 0;
        }
    }
}
