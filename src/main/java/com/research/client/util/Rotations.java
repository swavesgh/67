package com.research.client.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class Rotations {
    /** @return {yaw, pitch} to look from one point to another. */
    public static float[] to(Vec3 from, Vec3 to) {
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        return new float[]{Mth.wrapDegrees(yaw), Mth.clamp(pitch, -90f, 90f)};
    }

    public static float step(float current, float target, float max) {
        float diff = Mth.wrapDegrees(target - current);
        return current + Mth.clamp(diff, -max, max);
    }
}
