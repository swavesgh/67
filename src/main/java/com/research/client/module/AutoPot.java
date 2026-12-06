package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoPot extends Module {
    private final NumSetting health = add(new NumSetting("Health Below", 10, 1, 20, 1));
    private final NumSetting delay = add(new NumSetting("Delay (ticks)", 10, 1, 40, 1));
    private int timer;

    public AutoPot() { super("AutoPot", Category.COMBAT); }

    @Override public void onTick() {
        if (timer-- > 0 || mc.player.getHealth() > health.get()) return;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getItem(i);
            if (!s.is(Items.SPLASH_POTION)) continue;
            var contents = s.get(DataComponents.POTION_CONTENTS);
            if (contents == null) continue;
            boolean heal = false;
            for (MobEffectInstance e : contents.getAllEffects())
                if (e.getEffect().equals(MobEffects.INSTANT_HEALTH)) heal = true;
            if (!heal) continue;

            int prev = mc.player.getInventory().getSelectedSlot();
            float yaw = mc.player.getYRot(), pitch = mc.player.getXRot();
            mc.player.getInventory().setSelectedSlot(i);
            mc.player.connection.send(new ServerboundMovePlayerPacket.Rot(yaw, 90f, mc.player.onGround(), false));
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            mc.player.connection.send(new ServerboundMovePlayerPacket.Rot(yaw, pitch, mc.player.onGround(), false));
            mc.player.getInventory().setSelectedSlot(prev);
            timer = delay.getInt();
            return;
        }
    }
}
