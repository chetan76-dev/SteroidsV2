package com.steroidsv2.client.setting;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
    private final String name;
    private final T defaultValue;
    private T value;

    protected Setting(String name, T defaultValue) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Setting name is required");
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }
    public String getName() { return name; }
    public T getDefaultValue() { return defaultValue; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = normalize(value); }
    protected T normalize(T value) { return value == null ? defaultValue : value; }
    public abstract JsonElement serialize();
    public abstract void deserialize(JsonElement element);
}
