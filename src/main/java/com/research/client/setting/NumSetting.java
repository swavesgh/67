package com.research.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumSetting extends Setting {
    private double value;
    private final double min, max, step;
    public NumSetting(String name, double def, double min, double max, double step) {
        super(name); this.value = def; this.min = min; this.max = max; this.step = step;
    }
    public double get() { return value; }
    public int getInt() { return (int) Math.round(value); }
    private void set(double v) {
        v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, v));
    }
    @Override public String display() {
        return name + ": " + (step >= 1 ? String.valueOf((int) value) : String.format("%.2f", value));
    }
    @Override public void click(boolean left) { set(value + (left ? step : -step)); }
    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsDouble()); }
}
