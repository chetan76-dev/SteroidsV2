package com.steroidsv2.client.module;

public final class AntiBotModule extends ClientModule {
    public AntiBotModule(ModuleSource source) {
        super("Anti Bot", "Filters players missing from the server tab list in target selection.",
                ModuleCategory.COMBAT, source);
    }
    @Override public void onEnable() { TargetFilters.setBotFilter(this, true); }
    @Override public void onDisable() { TargetFilters.setBotFilter(this, false); }
}
