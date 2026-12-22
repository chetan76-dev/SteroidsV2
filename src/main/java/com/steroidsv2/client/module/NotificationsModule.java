package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.List;

public final class NotificationsModule extends ClientModule {
    private final NumberSetting duration = addSetting(
            new NumberSetting("Duration (seconds)", 2.5, 0.5, 8.0, 0.5));
    private final NotificationQueue notices = new NotificationQueue();

    public NotificationsModule(ModuleSource source) {
        super("Notifications", "Shows short on-screen messages when modules are toggled.",
                ModuleCategory.RENDER, source);
    }

    @Override
    public void onEnable() {
        registerEventListener(this);
    }

    @Override
    public void onDisable() {
        unregisterEventListener(this);
        notices.clear();
    }

    @SubscribeEvent
    public void onModuleToggle(ModuleToggleEvent event) {
        if (event.module == this) return;
        notices.add(event.module.getName()
                + (event.enabled ? " enabled" : " disabled"), System.nanoTime());
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        long lifetime = (long) (duration.getValue() * 1_000_000_000.0D);
        List<NotificationQueue.Notice> active = notices.active(System.nanoTime(), lifetime);
        int lineHeight = mc.fontRendererObj.FONT_HEIGHT + 3;
        int availableWidth = Math.max(0, event.resolution.getScaledWidth() - 16);
        int visible = Math.max(0, (event.resolution.getScaledHeight() - 16) / lineHeight);
        int y = 8;
        for (int i = 0; i < active.size() && i < visible; i++) {
            String text = mc.fontRendererObj.trimStringToWidth(active.get(i).text, availableWidth);
            int x = Math.max(0, event.resolution.getScaledWidth()
                    - mc.fontRendererObj.getStringWidth(text) - 8);
            mc.fontRendererObj.drawStringWithShadow(text, x, y, 0xFFFF5555);
            y += lineHeight;
        }
    }
}
