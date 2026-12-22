package com.steroidsv2.client.gui;

import com.steroidsv2.client.module.ThemeModule;
import com.steroidsv2.client.setting.ModeSetting;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ThemeSettingChangeTest {
    @Test
    public void enabledThemeAppliesAccentImmediatelyWhenSettingChanges() {
        ThemeModule theme = new ThemeModule();
        try {
            theme.setEnabled(true);
            ModeSetting accent = (ModeSetting) theme.getSettings().get(0);

            accent.setValue("Blue");
            theme.onSettingChanged(accent);

            assertEquals(0xFF4A8DFF, ClickGuiScreen.getAccentColor());
        } finally {
            if (theme.isEnabled()) theme.setEnabled(false);
        }
        assertEquals(0xFFE34242, ClickGuiScreen.getAccentColor());
    }
}
