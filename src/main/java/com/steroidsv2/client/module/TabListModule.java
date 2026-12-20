package com.steroidsv2.client.module;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class TabListModule extends ClientModule {
    public TabListModule(ModuleSource source) {
        super("Tab List", "Hides the vanilla player list overlay.",
                ModuleCategory.RENDER, source);
    }
    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.PLAYER_LIST) event.setCanceled(true);
    }
}
