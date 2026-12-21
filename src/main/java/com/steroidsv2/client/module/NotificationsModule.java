package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class NotificationsModule extends ClientModule {
    private final NumberSetting duration = addSetting(
            new NumberSetting("Duration (seconds)", 2.5, 0.5, 8.0, 0.5));
    private final List<Notice> notices = new ArrayList<Notice>();
    private boolean legacyEventBusRegistration;

    public NotificationsModule(ModuleSource source) {
        super("Notifications", "Shows short on-screen messages when modules are toggled.",
                ModuleCategory.RENDER, source);
    }

    @Override
    public void onEnable() {
        ModuleContext context = getContext();
        if (context == null) {
            // Preserve support for direct construction outside ModuleManager.
            MinecraftForge.EVENT_BUS.register(this);
            legacyEventBusRegistration = true;
        } else {
            context.getSubscriptions().subscribe(this);
        }
    }

    @Override
    public void onDisable() {
        if (legacyEventBusRegistration) {
            MinecraftForge.EVENT_BUS.unregister(this);
            legacyEventBusRegistration = false;
        }
        notices.clear();
    }

    @SubscribeEvent
    public void onModuleToggle(ModuleToggleEvent event) {
        if (event.module == this) return;
        notices.add(new Notice(event.module.getName()
                + (event.enabled ? " enabled" : " disabled"),
                System.currentTimeMillis()));
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        long now = System.currentTimeMillis();
        long lifetime = (long) (duration.getValue() * 1000.0D);
        Iterator<Notice> iterator = notices.iterator();
        int y = 8;
        while (iterator.hasNext()) {
            Notice notice = iterator.next();
            if (now - notice.created > lifetime) {
                iterator.remove();
                continue;
            }
            int width = mc.fontRendererObj.getStringWidth(notice.text);
            int x = event.resolution.getScaledWidth() - width - 8;
            mc.fontRendererObj.drawStringWithShadow(notice.text, x, y, 0xFFFF5555);
            y += mc.fontRendererObj.FONT_HEIGHT + 3;
        }
    }

    private static final class Notice {
        final String text;
        final long created;
        Notice(String text, long created) { this.text = text; this.created = created; }
    }
}
