package com.steroidsv2.client.module;

import com.steroidsv2.client.gui.ClickGuiScreen;
import com.steroidsv2.client.setting.ModeSetting;

public final class ThemeModule extends ClientModule {
    private final ModeSetting accent = addSetting(
            new ModeSetting("Accent", "Red", "Red", "Blue", "Purple", "Green"));

    public ThemeModule() {
        super("Theme / Colors", "Changes the Click GUI accent color.",
                ModuleCategory.UTILITY, ModuleSource.CUSTOM);
    }

    @Override public void onEnable() { apply(); }
    @Override public void onClientTick() { apply(); }

    @Override
    public void onSettingChanged(com.steroidsv2.client.setting.Setting<?> setting) {
        if (isEnabled() && setting == accent) apply();
    }
    @Override public void onDisable() { ClickGuiScreen.setAccentColor(0xFFE34242); }

    private void apply() {
        String color = accent.getValue();
        if ("Blue".equals(color)) ClickGuiScreen.setAccentColor(0xFF4A8DFF);
        else if ("Purple".equals(color)) ClickGuiScreen.setAccentColor(0xFFB36BFF);
        else if ("Green".equals(color)) ClickGuiScreen.setAccentColor(0xFF55C98A);
        else ClickGuiScreen.setAccentColor(0xFFE34242);
    }
}
