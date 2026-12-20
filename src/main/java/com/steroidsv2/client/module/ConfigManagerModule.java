package com.steroidsv2.client.module;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.setting.ModeSetting;

public final class ConfigManagerModule extends ClientModule {
    private final ModeSetting action = addSetting(
            new ModeSetting("Action", "Save", "Save", "Load"));

    public ConfigManagerModule() {
        this("Config Manager");
    }

    public ConfigManagerModule(String name) {
        super(name, "Saves or reloads the current SteroidsV2 configuration.",
                ModuleCategory.UTILITY, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        if ("Load".equals(action.getValue())) {
            ClientCore.get().getConfigManager().load();
        } else {
            ClientCore.get().saveConfig();
        }
    }
}
