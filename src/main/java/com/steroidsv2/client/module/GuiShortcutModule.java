package com.steroidsv2.client.module;

import com.steroidsv2.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;

public final class GuiShortcutModule extends ClientModule {
    public GuiShortcutModule(String name, String description) {
        this(name, description, ModuleSource.CUSTOM);
    }

    public GuiShortcutModule(String name, String description, ModuleSource source) {
        this(name, description, ModuleCategory.UTILITY, source);
    }

    public GuiShortcutModule(String name, String description, ModuleCategory category, ModuleSource source) {
        super(name, description, category, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen(true));
    }
}
