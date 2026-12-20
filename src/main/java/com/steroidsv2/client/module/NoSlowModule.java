package com.steroidsv2.client.module;

/**
 * Placeholder for No Slow. Forge 1.8.9 does not expose the input-update event
 * used by newer Forge versions; a proper implementation needs a client
 * movement hook/coremod rather than a late tick workaround.
 */
public final class NoSlowModule extends ClientModule {
    public NoSlowModule(ModuleSource source) {
        super("No Slow", "Pending a safe Minecraft 1.8.9 movement-input hook.",
                ModuleCategory.MOVEMENT, source);
    }
}
