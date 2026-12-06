package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.world.item.Items;

/** Auto-releases a drawn bow at a chosen charge (20 ticks = full power). */
public class BowRelease extends Module {
    private final NumSetting charge = add(new NumSetting("Charge Ticks", 20, 3, 20, 1));
    public BowRelease() { super("BowRelease", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player.isUsingItem() && mc.player.getUseItem().is(Items.BOW)
                && mc.player.getTicksUsingItem() >= charge.getInt()) {
            mc.gameMode.releaseUsingItem(mc.player);
        }
    }
}
