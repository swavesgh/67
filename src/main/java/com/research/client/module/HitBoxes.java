package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;

/** Applied by EntityMixin (pick radius). */
public class HitBoxes extends Module {
    private final NumSetting expand = add(new NumSetting("Expand", 0.2, 0.0, 1.0, 0.05));
    public HitBoxes() { super("HitBoxes", Category.COMBAT); }
    public double expand() { return expand.get(); }
}
