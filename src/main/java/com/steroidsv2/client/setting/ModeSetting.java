package com.steroidsv2.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;
    public ModeSetting(String name, String value, String... modes) {
        super(name, value);
        if (modes == null || modes.length == 0) throw new IllegalArgumentException("At least one mode is required");
        this.modes = Collections.unmodifiableList(Arrays.asList(modes.clone()));
        setValue(value);
    }
    public List<String> getModes() { return modes; }
    @Override protected String normalize(String value) { return modes.contains(value) ? value : getDefaultValue(); }
    @Override public JsonElement serialize() { return new JsonPrimitive(getValue()); }
    @Override public void deserialize(JsonElement element) { if (element != null && element.isJsonPrimitive()) setValue(element.getAsString()); }
}
