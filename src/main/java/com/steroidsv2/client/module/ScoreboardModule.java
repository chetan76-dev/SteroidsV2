package com.steroidsv2.client.module;

/** Placeholder until Forge 1.8.9 exposes a scoreboard-specific overlay event. */
public final class ScoreboardModule extends ClientModule {
    public ScoreboardModule(ModuleSource source) {
        super("Scoreboard", "Awaiting a safe scoreboard render hook.",
                ModuleCategory.RENDER, source);
    }
}
