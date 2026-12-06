package com.research.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BoolSetting extends Setting {
    private boolean value;
    public BoolSetting(String name, boolean def) { super(name); this.value = def; }
    public boolean get() { return value; }
    @Override public String display() { return name + ": " + (value ? "ON" : "OFF"); }
    @Override public void click(boolean left) { value = !value; }
    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { if (e.isJsonPrimitive()) value = e.getAsBoolean(); }
}
