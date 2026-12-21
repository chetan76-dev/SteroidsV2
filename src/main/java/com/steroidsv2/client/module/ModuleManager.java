package com.steroidsv2.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<ClientModule>();
    private final List<ModuleDescriptor> descriptors = new ArrayList<ModuleDescriptor>();
    private final Map<ClientModule, Boolean> registeredInstances =
            new IdentityHashMap<ClientModule, Boolean>();
    private final EnumMap<ModuleCategory, List<ClientModule>> byCategory =
            new EnumMap<ModuleCategory, List<ClientModule>>(ModuleCategory.class);

    public ModuleManager() {
        for (ModuleCategory category : ModuleCategory.values()) {
            byCategory.put(category, new ArrayList<ClientModule>());
        }
    }

    /** Compatibility path for all existing catalogue registrations. */
    public void register(final ClientModule module) {
        if (module == null) throw new IllegalArgumentException("Module cannot be null");
        register(new ModuleDescriptor(module.getName(), module.getCategory(), module.getSource(),
                new ModuleFactory() {
                    @Override public ClientModule create(ModuleContext context) { return module; }
                }));
    }

    public ClientModule register(ModuleDescriptor descriptor) {
        if (descriptor == null) throw new IllegalArgumentException("Module descriptor cannot be null");
        ensureUnique(descriptor.getName(), descriptor.getSource());

        ModuleSubscriptionScope subscriptions = new ModuleSubscriptionScope();
        ModuleContext context = new ModuleContext(descriptor, this, subscriptions);
        ClientModule module = descriptor.create(context);
        if (module == null) throw new IllegalArgumentException("Module factory returned null: " + descriptor.getId());
        if (registeredInstances.containsKey(module)) {
            throw new IllegalArgumentException("Module instance is already registered: " + module.getModuleId());
        }
        if (!module.getName().equalsIgnoreCase(descriptor.getName())
                || module.getCategory() != descriptor.getCategory()
                || module.getSource() != descriptor.getSource()) {
            throw new IllegalArgumentException("Factory metadata does not match descriptor: " + descriptor.getId());
        }

        module.attachContext(context);
        modules.add(module);
        descriptors.add(descriptor);
        registeredInstances.put(module, Boolean.TRUE);
        byCategory.get(module.getCategory()).add(module);
        return module;
    }

    private void ensureUnique(String name, ModuleSource source) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Module name is required");
        if (source == null) throw new IllegalArgumentException("Module source is required");
        for (ClientModule existing : modules) {
            if (existing.getName().equalsIgnoreCase(name) && existing.getSource() == source) {
                throw new IllegalArgumentException("Duplicate module/source: " + name + " [" + source + "]");
            }
        }
    }

    public List<ClientModule> getModules() { return Collections.unmodifiableList(modules); }
    public List<ModuleDescriptor> getDescriptors() { return Collections.unmodifiableList(descriptors); }

    public List<ClientModule> getModules(ModuleCategory category) {
        List<ClientModule> result = byCategory.get(category);
        return result == null ? Collections.<ClientModule>emptyList() : Collections.unmodifiableList(result);
    }

    public ClientModule find(String name, ModuleSource source) {
        for (ClientModule module : modules) {
            if (module.getName().equalsIgnoreCase(name) && module.getSource() == source) return module;
        }
        return null;
    }

    public ClientModule findById(String id) {
        if (id == null) return null;
        for (ClientModule module : modules) if (module.getModuleId().equalsIgnoreCase(id)) return module;
        return null;
    }

    public void onClientTick() {
        for (ClientModule module : new ArrayList<ClientModule>(modules)) {
            if (module.isEnabled()) module.onClientTick();
        }
    }
}
