package com.steroidsv2.client.module;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.network.PacketEvent;
import com.steroidsv2.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Local client commands intercepted from outgoing 1.8.9 chat packets. */
public final class CommandPrefixModule extends ClientModule {
    private final ModeSetting prefix = addSetting(new ModeSetting("Prefix", ".", ".", "!", ";"));

    public CommandPrefixModule(ModuleSource source) {
        super("Command Prefix", "Adds local toggle, panic, modules and help chat commands.",
                ModuleCategory.MISC, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.OUTBOUND
                || !(event.packet instanceof C01PacketChatMessage)) return;
        String message = ((C01PacketChatMessage) event.packet).getMessage();
        String marker = prefix.getValue();
        if (message == null || !message.startsWith(marker)) return;
        String command = message.substring(marker.length()).trim();
        if (command.isEmpty()) return;
        String[] parts = command.split("\\s+", 2);
        String name = parts[0].toLowerCase(java.util.Locale.ROOT);
        if ("toggle".equals(name) && parts.length > 1) {
            ClientModule target = findModule(parts[1]);
            if (target != null) {
                target.toggle();
                reply(target.isActionModule() ? target.getName() + " triggered"
                        : target.getName() + (target.isEnabled() ? " enabled" : " disabled"));
            } else reply("Module not found: " + parts[1]);
            event.setCanceled(true);
        } else if ("panic".equals(name)) {
            for (ClientModule module : ClientCore.get().getModuleManager().getModules()) {
                if (module != this && module.isEnabled()) module.setEnabled(false);
            }
            ClientCore.get().saveConfig();
            reply("Disabled active modules.");
            event.setCanceled(true);
        } else if ("modules".equals(name)) {
            reply("SteroidsV2: " + ClientCore.get().getModuleManager().getModules().size() + " registered modules");
            event.setCanceled(true);
        } else if ("help".equals(name)) {
            reply("Commands: " + marker + "toggle <module>, " + marker + "panic, " + marker + "modules");
            event.setCanceled(true);
        }
    }

    private ClientModule findModule(String query) {
        String wanted = query.trim();
        if (wanted.isEmpty()) return null;
        String[] sourceSplit = wanted.split("\\s+");
        ModuleSource requestedSource = null;
        if (sourceSplit.length > 1) {
            String last = sourceSplit[sourceSplit.length - 1];
            if ("S".equalsIgnoreCase(last) || "A".equalsIgnoreCase(last)) {
                requestedSource = ModuleSource.valueOf(last.toUpperCase(java.util.Locale.ROOT));
                wanted = wanted.substring(0, wanted.lastIndexOf(last)).trim();
            }
        }
        for (ClientModule module : ClientCore.get().getModuleManager().getModules()) {
            if (module.getName().equalsIgnoreCase(wanted)
                    && (requestedSource == null || module.getSource() == requestedSource)) return module;
        }
        return null;
    }

    private void reply(String text) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) mc.thePlayer.addChatMessage(
                new ChatComponentText("§c[SteroidsV2] §f" + text));
    }
}
