package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public class AutoTotem extends Module {
    private final NumSetting health = add(new NumSetting("Health Below", 20, 1, 20, 1));
    private final NumSetting delay = add(new NumSetting("Delay (ticks)", 2, 0, 10, 1));
    private int timer;

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }

    @Override public void onTick() {
        if (timer-- > 0) return;
        if (mc.player.getHealth() > health.get()) return;
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        for (int i = 0; i < 36; i++) {
            if (!mc.player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) continue;
            int slot = i < 9 ? i + 36 : i;
            // button 40 = swap with offhand
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot, 40,
                    ClickType.SWAP, mc.player);
            timer = delay.getInt();
            return;
        }
    }
}
