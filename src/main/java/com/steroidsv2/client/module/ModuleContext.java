package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;

/** Services and lifecycle-owned resources supplied to a descriptor factory. */
public final class ModuleContext {
    private final ModuleDescriptor descriptor;
    private final ModuleManager moduleManager;
    private final ModuleSubscriptionScope subscriptions;

    ModuleContext(ModuleDescriptor descriptor, ModuleManager moduleManager,
                  ModuleSubscriptionScope subscriptions) {
        this.descriptor = descriptor;
        this.moduleManager = moduleManager;
        this.subscriptions = subscriptions;
    }

    public ModuleDescriptor getDescriptor() { return descriptor; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public Minecraft getMinecraft() { return Minecraft.getMinecraft(); }
    public ModuleSubscriptionScope getSubscriptions() { return subscriptions; }
}
