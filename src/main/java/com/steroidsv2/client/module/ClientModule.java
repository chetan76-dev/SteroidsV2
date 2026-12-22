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
    private final List<Setting<?>> settings = new ArrayList<Setting<?>>();
    private boolean enabled;
    private int keyCode;
    private ModuleBindType bindType = ModuleBindType.TOGGLE;
    private ModuleContext context;

    protected ClientModule(String name, String description,
                           ModuleCategory category, ModuleSource source) {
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
    /** Stable form retained from the existing JSON configuration format. */
    public final String getModuleId() { return name + "@" + source.name(); }
    public final boolean isEnabled() { return enabled; }
    public final int getKeyCode() { return keyCode; }
    public final void setKeyCode(int keyCode) { this.keyCode = keyCode; }
    public final ModuleBindType getBindType() { return bindType; }

    public final void setBindType(ModuleBindType bindType) {
        this.bindType = bindType == null ? ModuleBindType.TOGGLE : bindType;
    }

    public final boolean isActionModule() { return bindType == ModuleBindType.ACTION; }
    public final List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }

    protected final <T extends Setting<?>> T addSetting(T setting) {
        if (setting == null) throw new IllegalArgumentException("Setting cannot be null");
        settings.add(setting);
        return setting;
    }

    /** Available to modules created through a descriptor factory; legacy modules return null. */
    public final ModuleContext getContext() { return context; }

    protected final void registerEventListener(Object listener) {
        if (context == null) MinecraftForge.EVENT_BUS.register(listener);
        else context.getSubscriptions().subscribe(listener);
    }

    protected final void unregisterEventListener(Object listener) {
        if (context == null) MinecraftForge.EVENT_BUS.unregister(listener);
        else context.getSubscriptions().unsubscribe(listener);
    }

    final void attachContext(ModuleContext context) {
        if (this.context != null) throw new IllegalStateException("Module already has a registration context");
        if (context == null) throw new IllegalArgumentException("Module context is required");
        this.context = context;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        this.enabled = enabled;
        ModuleSubscriptionScope scope = context == null ? null : context.getSubscriptions();
        Throwable failure = null;
        try {
            if (enabled && scope != null) scope.activate();
            if (enabled) onEnable();
            else onDisable();
        } catch (Throwable lifecycleFailure) {
            failure = lifecycleFailure;
        } finally {
            if (!enabled && scope != null) {
                try { scope.close(); }
                catch (Throwable cleanupFailure) {
                    if (failure == null) failure = cleanupFailure;
                    else failure.addSuppressed(cleanupFailure);
                }
            }
        }

        if (enabled && failure != null) {
            this.enabled = false;
            try { onDisable(); }
            catch (Throwable cleanupFailure) { failure.addSuppressed(cleanupFailure); }
            if (scope != null) {
                try { scope.close(); }
                catch (Throwable cleanupFailure) { failure.addSuppressed(cleanupFailure); }
            }
        }
        if (!enabled || failure == null) {
            MinecraftForge.EVENT_BUS.post(new ModuleToggleEvent(this, enabled));
        }
        if (failure != null) rethrow(failure);
    }

    private static void rethrow(Throwable failure) {
        if (failure instanceof RuntimeException) throw (RuntimeException) failure;
        if (failure instanceof Error) throw (Error) failure;
        throw new IllegalStateException("Module lifecycle failed", failure);
    }

    public final void toggle() {
        if (isActionModule()) { onAction(); return; }
        setEnabled(!enabled);
    }

    /** Called after a setting is changed through the Click GUI or configuration load. */
    public void onSettingChanged(Setting<?> setting) { }

    public void onAction() { }
    public void onEnable() { }
    public void onDisable() { }
    public void onClientTick() { }
}
