package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Base class for client modules. Game-specific behaviour belongs in subclasses. */
public abstract class ClientModule {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final ModuleSource source;
    private final List<Setting<?>> settings = new ArrayList<Setting<?>>();
    private boolean enabled;
    private int keyCode;

    protected ClientModule(String name, String description, ModuleCategory category, ModuleSource source) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Module name is required");
        this.name = name; this.description = description == null ? "" : description;
        this.category = category; this.source = source == null ? ModuleSource.CUSTOM : source;
    }
    public final String getName() { return name; }
    public final String getDescription() { return description; }
    public final ModuleCategory getCategory() { return category; }
    public final ModuleSource getSource() { return source; }
    public final boolean isEnabled() { return enabled; }
    public final int getKeyCode() { return keyCode; }
    public final void setKeyCode(int keyCode) { this.keyCode = Math.max(0, keyCode); }
    public final List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }
    protected final <T extends Setting<?>> T addSetting(T setting) { settings.add(setting); return setting; }
    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }
    public final void toggle() { setEnabled(!enabled); }
    public void onEnable() { }
    public void onDisable() { }
    public void onClientTick() { }
}
