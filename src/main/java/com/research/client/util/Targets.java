package com.research.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Targets {
    private static final Minecraft mc = Minecraft.getInstance();

    public static List<LivingEntity> valid(double range, boolean players, boolean mobs,
                                           boolean animals, boolean invisible, double fov) {
        List<LivingEntity> out = new ArrayList<>();
        if (mc.level == null || mc.player == null) return out;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive()) continue;
            if (mc.player.distanceToSqr(e) > range * range) continue;
            if (!invisible && le.isInvisible()) continue;
            boolean ok = (players && le instanceof Player)
                    || (mobs && le instanceof Monster)
                    || (animals && le instanceof Animal);
            if (!ok) continue;
            if (fov < 360 && angleTo(le) > fov / 2.0) continue;
            out.add(le);
        }
        return out;
    }

    public static void sort(List<LivingEntity> list, String mode) {
        if (mode.equals("Health")) list.sort(Comparator.comparingDouble(LivingEntity::getHealth));
        else list.sort(Comparator.comparingDouble(e -> mc.player.distanceToSqr(e)));
    }

    /** Angle in degrees between the player's view direction and the entity. */
    public static double angleTo(Entity e) {
        float[] r = Rotations.to(mc.player.getEyePosition(), e.getBoundingBox().getCenter());
        double dy = Mth.wrapDegrees(r[0] - mc.player.getYRot());
        double dp = r[1] - mc.player.getXRot();
        return Math.sqrt(dy * dy + dp * dp);
    }
}
