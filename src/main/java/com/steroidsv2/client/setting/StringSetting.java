package com.steroidsv2.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class StringSetting extends Setting<String> {
    public StringSetting(String name, String defaultValue) {
        super(name, defaultValue);
    }
    @Override public JsonElement serialize() { return new JsonPrimitive(getValue()); }
    @Override public void deserialize(JsonElement element) {
        if (element != null && !element.isJsonNull()) setValue(element.getAsString());
    }
}
