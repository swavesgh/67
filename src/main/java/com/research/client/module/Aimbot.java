package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import com.research.client.util.Rotations;
import com.research.client.util.Targets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class Aimbot extends Module {
    private final NumSetting range = add(new NumSetting("Range", 5.0, 2.0, 12.0, 0.5));
    private final NumSetting fov = add(new NumSetting("FOV", 90, 15, 360, 15));
    private final NumSetting speed = add(new NumSetting("Speed", 15, 1, 90, 1));
    private final ModeSetting part = add(new ModeSetting("Aim At", "Chest", "Head", "Chest", "Feet"));
    private final ModeSetting priority = add(new ModeSetting("Priority", "Distance", "Distance", "Health"));
    private final BoolSetting onlyClick = add(new BoolSetting("Only While Attacking", true));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
    private final BoolSetting animals = add(new BoolSetting("Animals", false));

    public Aimbot() { super("Aimbot", Category.COMBAT); }

    @Override public void onTick() {
        if (inScreen()) return;
        if (onlyClick.get() && !mc.options.keyAttack.isDown()) return;
        List<LivingEntity> t = Targets.valid(range.get(), players.get(), mobs.get(), animals.get(), false, fov.get());
        if (t.isEmpty()) return;
        Targets.sort(t, priority.get());
        LivingEntity e = t.get(0);
        double h = e.getBbHeight();
        double y = part.is("Head") ? h * 0.9 : part.is("Chest") ? h * 0.6 : h * 0.1;
        Vec3 p = new Vec3(e.getX(), e.getY() + y, e.getZ());
        float[] r = Rotations.to(mc.player.getEyePosition(), p);
        mc.player.setYRot(Rotations.step(mc.player.getYRot(), r[0], (float) speed.get()));
        mc.player.setXRot(Rotations.step(mc.player.getXRot(), r[1], (float) speed.get()));
    }
}
