package com.steroidsv2.client.module;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.setting.ModeSetting;

public final class ProfilesModule extends ClientModule {
    private final ModeSetting profile = addSetting(
            new ModeSetting("Profile", "default", "default", "pvp", "bedwars"));
    private final ModeSetting action = addSetting(
            new ModeSetting("Action", "Save", "Save", "Load"));

    public ProfilesModule() {
        super("Profiles", "Saves or loads a named client configuration profile.",
                ModuleCategory.UTILITY, ModuleSource.CUSTOM);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        if ("Load".equals(action.getValue())) {
            ClientCore.get().getConfigManager().loadProfile(profile.getValue());
        } else if ("default".equals(profile.getValue())) {
            ClientCore.get().saveConfig();
        } else {
            ClientCore.get().getConfigManager().saveProfile(profile.getValue());
        }
    }
}
