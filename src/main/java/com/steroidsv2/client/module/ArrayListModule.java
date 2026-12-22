package com.steroidsv2.client.module;

import com.steroidsv2.client.core.ClientCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ArrayListModule extends ClientModule {
    public ArrayListModule(ModuleSource source) {
        super("ArrayList", "Displays enabled SteroidsV2 modules on screen.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() { registerEventListener(this); }
    @Override public void onDisable() { unregisterEventListener(this); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        List<ClientModule> enabled = new ArrayList<ClientModule>();
        for (ClientModule module : ClientCore.get().getModuleManager().getModules()) {
            if (module.isEnabled() && module != this) enabled.add(module);
        }
        Collections.sort(enabled, new Comparator<ClientModule>() {
            @Override public int compare(ClientModule a, ClientModule b) {
                return mc.fontRendererObj.getStringWidth(b.getName())
                        - mc.fontRendererObj.getStringWidth(a.getName());
            }
        });
        ScaledResolution resolution = new ScaledResolution(mc);
        int screenWidth = resolution.getScaledWidth();
        int visibleRows = ArrayListLayout.visibleRows(
                enabled.size(), resolution.getScaledHeight(), mc.fontRendererObj.FONT_HEIGHT);
        int maxTextWidth = ArrayListLayout.maximumTextWidth(screenWidth);
        int y = 4;
        for (int i = 0; i < visibleRows; i++) {
            String label = mc.fontRendererObj.trimStringToWidth(
                    enabled.get(i).getName(), maxTextWidth);
            int width = mc.fontRendererObj.getStringWidth(label);
            mc.fontRendererObj.drawStringWithShadow(label,
                    screenWidth - width - 4, y, 0xFF5555);
            y += mc.fontRendererObj.FONT_HEIGHT + 2;
        }
    }
}
