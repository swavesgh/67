package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;

public class Sprint extends Module {
    private final BoolSetting omni = add(new BoolSetting("Omni-directional", false));
    public Sprint() { super("Sprint", Category.MOVEMENT); }

    @Override public void onTick() {
        boolean forward = mc.options.keyUp.isDown();
        boolean any = forward || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
        boolean moving = omni.get() ? any : forward;
        if (moving && !mc.player.horizontalCollision && !mc.player.isShiftKeyDown()
                && mc.player.getFoodData().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
    }
}
