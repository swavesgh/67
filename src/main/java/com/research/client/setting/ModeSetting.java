package com.research.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting {
    private final String[] modes;
    private int index;
    public ModeSetting(String name, String def, String... modes) {
        super(name); this.modes = modes;
        for (int i = 0; i < modes.length; i++) if (modes[i].equals(def)) index = i;
    }
    public String get() { return modes[index]; }
    public boolean is(String m) { return modes[index].equals(m); }
    @Override public String display() { return name + ": " + modes[index]; }
    @Override public void click(boolean left) {
        index = (index + (left ? 1 : modes.length - 1)) % modes.length;
    }
    @Override public JsonElement save() { return new JsonPrimitive(modes[index]); }
    @Override public void load(JsonElement e) {
        if (!e.isJsonPrimitive()) return;
        for (int i = 0; i < modes.length; i++) if (modes[i].equals(e.getAsString())) index = i;
    }
}
