package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

public final class ScoreboardModule extends ClientModule {
    private Scoreboard activeScoreboard;
    private ScoreObjective savedObjective;

    public ScoreboardModule(ModuleSource source) {
        super("Scoreboard", "Hides the sidebar scoreboard while enabled.",
                ModuleCategory.RENDER, source);
    }

    @Override public void onEnable() {
        activeScoreboard = null;
        savedObjective = null;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) {
            restoreActiveScoreboard();
            return;
        }

        Scoreboard scoreboard = mc.theWorld.getScoreboard();
        if (activeScoreboard != scoreboard) {
            restoreActiveScoreboard();
            activeScoreboard = scoreboard;
            savedObjective = scoreboard.getObjectiveInDisplaySlot(1);
        }

        ScoreObjective current = scoreboard.getObjectiveInDisplaySlot(1);
        if (current != null) {
            // Keep the latest server-provided objective so disable restores
            // the current sidebar rather than an obsolete earlier objective.
            savedObjective = current;
            scoreboard.setObjectiveInDisplaySlot(1, null);
        }
    }

    @Override public void onDisable() {
        restoreActiveScoreboard();
    }

    private void restoreActiveScoreboard() {
        if (activeScoreboard != null && savedObjective != null) {
            activeScoreboard.setObjectiveInDisplaySlot(1, savedObjective);
        }
        activeScoreboard = null;
        savedObjective = null;
    }
}
