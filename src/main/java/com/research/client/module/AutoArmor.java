package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class AutoArmor extends Module {
    private final NumSetting delay = add(new NumSetting("Delay (ticks)", 4, 0, 20, 1));
    private final BoolSetting upgrade = add(new BoolSetting("Replace Worse", true));
    private int timer;

    public AutoArmor() { super("AutoArmor", Category.COMBAT); }

    private static double score(ItemStack s) {
        ItemAttributeModifiers m = s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double v = 0;
        for (ItemAttributeModifiers.Entry e : m.modifiers()) {
            if (e.attribute().equals(Attributes.ARMOR)) v += e.modifier().amount();
            else if (e.attribute().equals(Attributes.ARMOR_TOUGHNESS)) v += e.modifier().amount() * 0.5;
        }
        return v;
    }

    private static EquipmentSlot slotOf(ItemStack s) {
        var eq = s.get(DataComponents.EQUIPPABLE);
        return eq == null ? null : eq.slot();
    }

    @Override public void onTick() {
        if (timer-- > 0) return;
        EquipmentSlot[] order = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int a = 0; a < 4; a++) {
            ItemStack worn = mc.player.getItemBySlot(order[a]);
            if (!worn.isEmpty() && !upgrade.get()) continue;
            double best = worn.isEmpty() ? 0 : score(worn);
            int bestSlot = -1;
            for (int i = 0; i < 36; i++) {
                ItemStack s = mc.player.getInventory().getItem(i);
                if (slotOf(s) != order[a]) continue;
                if (score(s) > best) { best = score(s); bestSlot = i; }
            }
            if (bestSlot == -1) continue;
            int invSlot = bestSlot < 9 ? bestSlot + 36 : bestSlot;
            int armorSlot = 5 + a; // 5..8 = head..feet in the player inventory menu
            int id = mc.player.inventoryMenu.containerId;
            mc.gameMode.handleInventoryMouseClick(id, invSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(id, armorSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(id, invSlot, 0, ClickType.PICKUP, mc.player);
            timer = delay.getInt();
            return;
        }
    }
}
