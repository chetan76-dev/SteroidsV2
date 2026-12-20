package com.steroidsv2.client.module;

import com.steroidsv2.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;

public final class GuiShortcutModule extends ClientModule {
    public GuiShortcutModule(String name, String description) {
        super(name, description, ModuleCategory.UTILITY, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen(true));
    }
}
