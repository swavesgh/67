package com.research.client.mixin;

import com.research.client.core.ModuleManager;
import com.research.client.module.Velocity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class PacketListenerMixin {
    // TAIL: by now the packet is on the main thread and vanilla has applied the knockback.
    @Inject(method = "handleSetEntityMotion", at = @At("TAIL"))
    private void rc$velocity(ClientboundSetEntityMotionPacket p, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Velocity v = ModuleManager.get(Velocity.class);
        if (v == null || !v.isEnabled() || !ModuleManager.active()) return;
        if (mc.player == null || p.id() != mc.player.getId()) return;
        Vec3 m = p.movement();
        mc.player.setDeltaMovement(m.x * v.h(), m.y * v.v(), m.z * v.h());
    }
}
