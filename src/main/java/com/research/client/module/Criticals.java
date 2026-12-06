package com.research.client.module;

import com.research.client.core.Category;
import com.research.client.core.Module;
import com.research.client.setting.*;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** Logic lives in GameModeMixin (runs just before each attack). */
public class Criticals extends Module {
    public final NumSetting height = add(new NumSetting("Height", 0.0625, 0.01, 0.2, 0.005));

    public Criticals() { super("Criticals", Category.COMBAT); }

    public void apply() {
        if (mc.player == null || !mc.player.onGround() || mc.player.isInWater()
                || mc.player.isInLava() || mc.player.onClimbable()) return;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + height.get(), z, false, false));
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
    }
}
