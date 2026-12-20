package com.steroidsv2.client.module;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ScoreboardModule extends ClientModule {
    public ScoreboardModule(ModuleSource source) {
        super("Scoreboard", "Hides the vanilla scoreboard overlay.",
                ModuleCategory.RENDER, source);
    }
    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.SCOREBOARD) event.setCanceled(true);
    }
}
