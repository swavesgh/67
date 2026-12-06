package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import com.research.client.util.Targets;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Uses the vanilla glow outline so it needs no custom rendering. */
public class ESP extends Module {
    private final NumSetting range = add(new NumSetting("Range", 64, 8, 128, 8));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
    private final BoolSetting animals = add(new BoolSetting("Animals", false));

    public ESP() { super("ESP", Category.RENDER); }

    @Override public void onTick() {
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity && e != mc.player) e.setGlowingTag(false);
        for (LivingEntity e : Targets.valid(range.get(), players.get(), mobs.get(), animals.get(), true, 360))
            e.setGlowingTag(true);
    }

    @Override protected void onDisable() {
        if (mc.level == null) return;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity && e != mc.player) e.setGlowingTag(false);
    }
}
