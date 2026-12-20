package com.steroidsv2.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
    private final double minimum, maximum, step;
    public NumberSetting(String name, double value, double minimum, double maximum, double step) {
        super(name, value);
        if (minimum > maximum || step <= 0) throw new IllegalArgumentException("Invalid number setting bounds");
        this.minimum = minimum; this.maximum = maximum; this.step = step;
        setValue(value);
    }
    public double getMinimum() { return minimum; }
    public double getMaximum() { return maximum; }
    public double getStep() { return step; }
    @Override protected Double normalize(Double value) {
        double bounded = Math.max(minimum, Math.min(maximum, value == null ? getDefaultValue() : value));
        double snapped = minimum + Math.round((bounded - minimum) / step) * step;
        return Math.max(minimum, Math.min(maximum, snapped));
    }
    @Override public JsonElement serialize() { return new JsonPrimitive(getValue()); }
    @Override public void deserialize(JsonElement element) { if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) setValue(element.getAsDouble()); }
}
