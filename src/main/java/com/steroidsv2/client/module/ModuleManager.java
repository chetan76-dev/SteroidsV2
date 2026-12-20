package com.steroidsv2.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<ClientModule>();
    private final EnumMap<ModuleCategory, List<ClientModule>> byCategory = new EnumMap<ModuleCategory, List<ClientModule>>(ModuleCategory.class);
    public ModuleManager() { for (ModuleCategory c : ModuleCategory.values()) byCategory.put(c, new ArrayList<ClientModule>()); }
    public void register(ClientModule module) {
        if (module == null) throw new IllegalArgumentException("Module cannot be null");
        if (module.getCategory() == null) throw new IllegalArgumentException("Module category is required");
        for (ClientModule existing : modules) {
            if (existing.getName().equalsIgnoreCase(module.getName()) && existing.getSource() == module.getSource())
                throw new IllegalArgumentException("Duplicate module/source: " + module.getName() + " [" + module.getSource() + "]");
        }
        modules.add(module);
        if (module.getCategory() != null) byCategory.get(module.getCategory()).add(module);
    }
    public List<ClientModule> getModules() { return Collections.unmodifiableList(modules); }
    public List<ClientModule> getModules(ModuleCategory category) { return Collections.unmodifiableList(byCategory.get(category)); }
    public ClientModule find(String name, ModuleSource source) {
        for (ClientModule m : modules) if (m.getName().equalsIgnoreCase(name) && m.getSource() == source) return m;
        return null;
    }
    public void onClientTick() { for (ClientModule module : new ArrayList<ClientModule>(modules)) if (module.isEnabled()) module.onClientTick(); }
}
