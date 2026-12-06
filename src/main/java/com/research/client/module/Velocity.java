package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;

/** Applied by PacketListenerMixin when the knockback packet arrives. */
public class Velocity extends Module {
    private final NumSetting horizontal = add(new NumSetting("Horizontal %", 0, 0, 100, 5));
    private final NumSetting vertical = add(new NumSetting("Vertical %", 0, 0, 100, 5));
    public Velocity() { super("Velocity", Category.COMBAT); }
    public double h() { return horizontal.get() / 100.0; }
    public double v() { return vertical.get() / 100.0; }
}
