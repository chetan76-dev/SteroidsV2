package com.steroidsv2.client.module;

/** Stable registration metadata and factory for a module implementation. */
public final class ModuleDescriptor {
    private final String name;
    private final ModuleCategory category;
    private final ModuleSource source;
    private final ModuleFactory factory;

    public ModuleDescriptor(String name, ModuleCategory category,
                            ModuleSource source, ModuleFactory factory) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name is required");
        }
        if (category == null) {
            throw new IllegalArgumentException("Module category is required");
        }
        if (source == null) {
            throw new IllegalArgumentException("Module source is required");
        }
        if (factory == null) {
            throw new IllegalArgumentException("Module factory is required");
        }
        this.name = name;
        this.category = category;
        this.source = source;
        this.factory = factory;
    }

    public String getName() { return name; }
    public ModuleCategory getCategory() { return category; }
    public ModuleSource getSource() { return source; }

    /** Matches the established configuration object key exactly. */
    public String getId() { return name + "@" + source.name(); }

    public ClientModule create(ModuleContext context) { return factory.create(context); }
}
