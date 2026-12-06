package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Random;

public class AutoClicker extends Module {
    private final NumSetting minCps = add(new NumSetting("Min CPS", 8, 1, 20, 1));
    private final NumSetting maxCps = add(new NumSetting("Max CPS", 12, 1, 20, 1));
    private final BoolSetting cooldown = add(new BoolSetting("Respect Cooldown", false));
    private final Random rng = new Random();
    private long next;

    public AutoClicker() { super("AutoClicker", Category.COMBAT); }

    @Override public void onTick() {
        if (inScreen() || !mc.options.keyAttack.isDown()) return;
        if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.ENTITY) return;
        long now = System.currentTimeMillis();
        if (now < next) return;
        if (cooldown.get() && mc.player.getAttackStrengthScale(0.5f) < 0.9f) return;
        double lo = Math.min(minCps.get(), maxCps.get()), hi = Math.max(minCps.get(), maxCps.get());
        double cps = lo + rng.nextDouble() * (hi - lo);
        next = now + (long) (1000.0 / cps);
        mc.gameMode.attack(mc.player, ((EntityHitResult) mc.hitResult).getEntity());
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
