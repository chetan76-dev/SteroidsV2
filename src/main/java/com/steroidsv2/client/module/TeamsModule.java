package com.steroidsv2.client.module;

public final class TeamsModule extends ClientModule {
    public TeamsModule(ModuleSource source) {
        super("Teams", "Filters teammates from supported target-selection modules.",
                ModuleCategory.COMBAT, source);
    }
    @Override public void onEnable() { TargetFilters.setTeamFilter(this, true); }
    @Override public void onDisable() { TargetFilters.setTeamFilter(this, false); }
}
