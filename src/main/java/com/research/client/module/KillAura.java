package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import com.research.client.util.Rotations;
import com.research.client.util.Targets;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public class KillAura extends Module {
    private final NumSetting range = add(new NumSetting("Range", 3.8, 2.0, 6.0, 0.1));
    private final NumSetting cps = add(new NumSetting("CPS", 10, 1, 20, 1));
    private final NumSetting fov = add(new NumSetting("FOV", 360, 30, 360, 15));
    private final BoolSetting cooldown = add(new BoolSetting("Cooldown Sync", true));
    private final BoolSetting rotate = add(new BoolSetting("Rotate", true));
    private final NumSetting rotSpeed = add(new NumSetting("Rot Speed", 60, 5, 180, 5));
    private final ModeSetting priority = add(new ModeSetting("Priority", "Distance", "Distance", "Health"));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
    private final BoolSetting animals = add(new BoolSetting("Animals", false));
    private final BoolSetting invisible = add(new BoolSetting("Invisibles", false));
    private long last;

    public KillAura() { super("KillAura", Category.COMBAT); }

    @Override public void onTick() {
        if (inScreen()) return;
        List<LivingEntity> t = Targets.valid(range.get(), players.get(), mobs.get(),
                animals.get(), invisible.get(), fov.get());
        if (t.isEmpty()) return;
        Targets.sort(t, priority.get());
        LivingEntity target = t.get(0);

        if (rotate.get()) {
            float[] r = Rotations.to(mc.player.getEyePosition(), target.getBoundingBox().getCenter());
            mc.player.setYRot(Rotations.step(mc.player.getYRot(), r[0], (float) rotSpeed.get()));
            mc.player.setXRot(Rotations.step(mc.player.getXRot(), r[1], (float) rotSpeed.get()));
        }

        boolean ready;
        if (cooldown.get()) ready = mc.player.getAttackStrengthScale(0.5f) >= 0.95f;
        else ready = System.currentTimeMillis() - last >= 1000.0 / cps.get();
        if (!ready) return;

        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
        last = System.currentTimeMillis();
    }
}
