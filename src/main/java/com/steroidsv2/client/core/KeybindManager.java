
package com.steroidsv2.client.core;

import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;

import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;

public final class KeybindManager {

    private final ModuleManager modules;

    private final Map<ClientModule, KeyBinding> bindings =
            new HashMap<ClientModule, KeyBinding>();

    private final KeyBinding clickGui = new KeyBinding(
            "key.steroidsv2.clickgui",
            Keyboard.KEY_RSHIFT,
            "key.categories.steroidsv2"
    );

    public KeybindManager(ModuleManager modules) {
        this.modules = modules;
    }

    public void register() {
        ClientRegistry.registerKeyBinding(clickGui);
    }

    public void registerModuleBindings() {
        for (ClientModule module : modules.getModules()) {
            if (bindings.containsKey(module)) {
                continue;
            }

            String name = "key.steroidsv2.module."
                    + module.getName().toLowerCase().replace(' ', '_')
                    + "." + module.getSource().name().toLowerCase();

            KeyBinding binding = new KeyBinding(
                    name,
                    module.getKeyCode(),
                    "key.categories.steroidsv2"
            );

            ClientRegistry.registerKeyBinding(binding);
            bindings.put(module, binding);
        }
    }

    public boolean consumeClickGuiPress() {
        return clickGui.isPressed();
    }

    public int getClickGuiKey() {
        return clickGui.getKeyCode();
    }

    public void setClickGuiKey(int keyCode) {
        applyKeyCode(clickGui, keyCode);
        KeyBinding.resetKeyBindingArrayAndHash();
        Minecraft.getMinecraft().gameSettings.saveOptions();
    }

    /**
     * Applies configuration values to already-registered bindings after a live profile switch.
     */
    public void synchronizeConfiguredKeys(int guiKeyCode) {
        applyKeyCode(clickGui, guiKeyCode);
        for (Map.Entry<ClientModule, KeyBinding> entry : bindings.entrySet()) {
            applyKeyCode(entry.getValue(), entry.getKey().getKeyCode());
        }
        KeyBinding.resetKeyBindingArrayAndHash();
        Minecraft.getMinecraft().gameSettings.saveOptions();
    }

    public static int mouseButtonKeyCode(int mouseButton) {
        return -100 + mouseButton;
    }

    static void applyKeyCode(KeyBinding binding, int keyCode) {
        if (binding != null) {
            binding.setKeyCode(keyCode);
        }
    }

    public boolean isClickGuiKey(int keyCode) {
        return clickGui.getKeyCode() == keyCode;
    }

    public void setModuleKey(ClientModule module, int keyCode) {
        if (module == null) {
            return;
        }

        module.setKeyCode(keyCode);

        KeyBinding binding = bindings.get(module);

        if (binding != null) {
            applyKeyCode(binding, keyCode);
            KeyBinding.resetKeyBindingArrayAndHash();
        }
    }

    public boolean poll() {
        boolean changed = false;

        for (Map.Entry<ClientModule, KeyBinding> entry
                : bindings.entrySet()) {

            ClientModule module = entry.getKey();
            KeyBinding binding = entry.getValue();

            while (binding.isPressed()) {
                if (module.isActionModule()) {
                    module.onAction();
                } else {
                    module.toggle();
                }

                changed = true;
            }
        }

        return changed;
    }
}
