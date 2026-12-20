
package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.Setting;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class ClientModule {

    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final ModuleSource source;

    private final List<Setting<?>> settings =
            new ArrayList<Setting<?>>();

    private boolean enabled;
    private int keyCode;

    private ModuleBindType bindType = ModuleBindType.TOGGLE;

    protected ClientModule(
            String name,
            String description,
            ModuleCategory category,
            ModuleSource source
    ) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name is required");
        }

        this.name = name;
        this.description = description == null ? "" : description;
        this.category = category;
        this.source = source == null ? ModuleSource.CUSTOM : source;
    }

    public final String getName() { return name; }

    public final String getDescription() { return description; }

    public final ModuleCategory getCategory() { return category; }

    public final ModuleSource getSource() { return source; }

    public final boolean isEnabled() { return enabled; }

    public final int getKeyCode() { return keyCode; }

    public final void setKeyCode(int keyCode) {
        this.keyCode = Math.max(0, keyCode);
    }

    public final ModuleBindType getBindType() { return bindType; }

    public final void setBindType(ModuleBindType bindType) {
        this.bindType = bindType == null
                ? ModuleBindType.TOGGLE
                : bindType;
    }

    public final boolean isActionModule() {
        return bindType == ModuleBindType.ACTION;
    }

    public final List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    protected final <T extends Setting<?>> T addSetting(T setting) {
        if (setting == null) {
            throw new IllegalArgumentException("Setting cannot be null");
        }
        settings.add(setting);
        return setting;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        this.enabled = enabled;

        if (enabled) onEnable();
        else onDisable();
        MinecraftForge.EVENT_BUS.post(new ModuleToggleEvent(this, enabled));
    }

    public final void toggle() {
        // Action modules perform their action when clicked or keybound;
        // they are not persistent ON/OFF modules.
        if (isActionModule()) {
            onAction();
            return;
        }
        setEnabled(!enabled);
    }

    public void onAction() { }

    public void onEnable() { }

    public void onDisable() { }

    public void onClientTick() { }
}
