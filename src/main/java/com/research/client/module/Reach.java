package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;

/** Applied by PlayerMixin (client-side targeting range). The server still enforces its own limit. */
public class Reach extends Module {
    private final NumSetting distance = add(new NumSetting("Distance", 4.5, 3.0, 6.0, 0.1));
    public Reach() { super("Reach", Category.COMBAT); }
    public double distance() { return distance.get(); }
}
