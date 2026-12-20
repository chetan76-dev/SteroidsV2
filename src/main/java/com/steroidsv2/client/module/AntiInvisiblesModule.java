package com.steroidsv2.client.module;

public final class AntiInvisiblesModule extends ClientModule {
    public AntiInvisiblesModule(ModuleSource source) {
        super("Anti Invisibles", "Filters invisible players from supported target modules.",
                ModuleCategory.RENDER, source);
    }
    @Override public void onEnable() { TargetFilters.ignoreInvisible = true; }
    @Override public void onDisable() { TargetFilters.ignoreInvisible = false; }
}
