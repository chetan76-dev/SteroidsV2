package com.steroidsv2.client.module;

import com.steroidsv2.client.core.ClientCore;

public final class PanicModule extends ClientModule {
    public PanicModule(ModuleSource source) {
        this("Panic", source);
    }

    public PanicModule(String name, ModuleSource source) {
        super(name, "Disables all active modules immediately.",
                ModuleCategory.MISC, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        ClientCore core = ClientCore.get();
        for (ClientModule module : core.getModuleManager().getModules()) {
            if (module != this && module.isEnabled()) module.setEnabled(false);
        }
        core.saveConfig();
    }
}
