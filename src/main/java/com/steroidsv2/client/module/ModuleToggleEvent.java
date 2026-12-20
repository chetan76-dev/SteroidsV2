package com.steroidsv2.client.module;

import net.minecraftforge.fml.common.eventhandler.Event;

public final class ModuleToggleEvent extends Event {
    public final ClientModule module;
    public final boolean enabled;
    public ModuleToggleEvent(ClientModule module, boolean enabled) {
        this.module = module;
        this.enabled = enabled;
    }
}
