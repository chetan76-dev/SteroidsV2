package com.steroidsv2.client.module;

import com.steroidsv2.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;

public final class GuiModule extends ClientModule {
    public GuiModule(ModuleSource source) {
        super("GUI", "Opens the SteroidsV2 Click GUI.",
                ModuleCategory.RENDER, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen());
    }
}
