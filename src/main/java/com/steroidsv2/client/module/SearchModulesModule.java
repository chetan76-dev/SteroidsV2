package com.steroidsv2.client.module;

import com.steroidsv2.client.gui.ClickGuiScreen;
import net.minecraft.client.Minecraft;

public final class SearchModulesModule extends ClientModule {
    public SearchModulesModule() {
        super("Search Modules", "Opens the Click GUI with module search focused.",
                ModuleCategory.UTILITY, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen(true));
    }
}
