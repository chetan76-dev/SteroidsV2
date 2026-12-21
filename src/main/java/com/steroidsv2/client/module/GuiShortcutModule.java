package com.steroidsv2.client.module;

import com.steroidsv2.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;

public final class GuiShortcutModule extends ClientModule {
    public GuiShortcutModule(String name, String description) {
        this(name, description, ModuleSource.CUSTOM);
    }

    public GuiShortcutModule(String name, String description, ModuleSource source) {
        super(name, description, ModuleCategory.UTILITY, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen(true));
    }
}
