
package com.steroidsv2.client.core;

import com.steroidsv2.client.config.ConfigManager;
import com.steroidsv2.client.gui.ClickGuiScreen;
import com.steroidsv2.client.module.ModuleManager;
import com.steroidsv2.client.module.ModuleCatalogue;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.network.PacketHook;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.File;

public final class ClientCore {
    private static final ClientCore INSTANCE = new ClientCore();

    private final ModuleManager moduleManager = new ModuleManager();
    private final ConfigManager configManager = new ConfigManager(moduleManager);
    private final KeybindManager keybindManager = new KeybindManager(moduleManager);

    private boolean initialized;

    private ClientCore() { }

    public static ClientCore get() {
        return INSTANCE;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public KeybindManager getKeybindManager() {
        return keybindManager;
    }

    public void registerModule(ClientModule module) {
        moduleManager.register(module);

        if (initialized) {
            configManager.load();
            keybindManager.registerModuleBindings();
        }
    }

    public void setConfigDirectory(File directory) {
        configManager.setDirectory(directory);
    }

    public void initialize() {
        if (initialized) return;

        ModuleCatalogue.register(moduleManager);

        initialized = true;

        keybindManager.register();
        configManager.load();
        keybindManager.registerModuleBindings();

        keybindManager.setClickGuiKey(configManager.getGuiKeyCode());

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(PacketHook.INSTANCE);

        System.out.println("[SteroidsV2] Core initialized for Minecraft 1.8.9");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        if (keybindManager.poll()) {
            configManager.save();
        }

        if (keybindManager.consumeClickGuiPress()) {
            Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen());
        }

        if (Minecraft.getMinecraft().theWorld != null) {
            moduleManager.onClientTick();
        }
    }

    public void saveConfig() {
        configManager.save();
    }

    public void loadConfig() {
        configManager.load();
        keybindManager.synchronizeConfiguredKeys(configManager.getGuiKeyCode());
    }

    public void loadProfile(String name) {
        configManager.loadProfile(name);
        keybindManager.synchronizeConfiguredKeys(configManager.getGuiKeyCode());
    }

    public void setGuiKey(int keyCode) {
        keybindManager.setClickGuiKey(keyCode);
        configManager.setGuiKeyCode(keyCode);
        configManager.save();
    }
}
