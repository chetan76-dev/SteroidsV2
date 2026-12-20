package com.steroidsv2.client.core;

import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;
import java.util.HashMap;
import java.util.Map;

public final class KeybindManager {
    private final ModuleManager modules;
    private final Map<ClientModule, KeyBinding> bindings = new HashMap<ClientModule, KeyBinding>();
    private final KeyBinding clickGui = new KeyBinding("key.steroidsv2.clickgui", Keyboard.KEY_RSHIFT, "key.categories.steroidsv2");
    public KeybindManager(ModuleManager modules) { this.modules = modules; }
    public void register() { ClientRegistry.registerKeyBinding(clickGui); }
    public boolean consumeClickGuiPress() { return clickGui.isPressed(); }
    public void registerModuleBindings() {
        for (ClientModule module : modules.getModules()) {
            if (bindings.containsKey(module)) continue;
            KeyBinding binding = new KeyBinding("key.steroidsv2.module." + module.getName().toLowerCase().replace(' ', '_'), module.getKeyCode(), "key.categories.steroidsv2");
            ClientRegistry.registerKeyBinding(binding);
            bindings.put(module, binding);
        }
    }
    public boolean poll() {
        boolean changed = false;
        for (Map.Entry<ClientModule, KeyBinding> entry : bindings.entrySet()) {
            while (entry.getValue().isPressed()) { entry.getKey().toggle(); changed = true; }
        }
        return changed;
    }
}
