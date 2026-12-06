package com.research.client.core;

import com.mojang.blaze3d.platform.InputConstants;
import com.research.client.module.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();

    /** True whenever the player is in a world. */
    public static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.level != null;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> c) {
        for (Module m : modules) if (m.getClass() == c) return (T) m;
        return null;
    }

    public static List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == c) out.add(m);
        return out;
    }

    public static void init() {
        modules.add(new KillAura());
        modules.add(new Aimbot());
        modules.add(new TriggerBot());
        modules.add(new AutoClicker());
        modules.add(new Criticals());
        modules.add(new Reach());
        modules.add(new Velocity());
        modules.add(new HitBoxes());
        modules.add(new AutoTotem());
        modules.add(new AutoArmor());
        modules.add(new AutoPot());
        modules.add(new BowRelease());
        modules.add(new Sprint());
        modules.add(new ESP());

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!active()) {
                for (Module m : modules) if (m.isEnabled()) m.setEnabled(false);
                return;
            }
            boolean noScreen = mc.gui.screen() == null;
            for (Module m : modules) {
                if (noScreen && m.getKey() != -1) {
                    boolean down = InputConstants.isKeyDown(mc.getWindow(), m.getKey());
                    if (down && !m.keyWasDown) m.toggle();
                    m.keyWasDown = down;
                }
                if (m.isEnabled()) m.onTick();
            }
        });
    }
}
