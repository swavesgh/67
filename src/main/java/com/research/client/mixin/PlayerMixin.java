package com.research.client.mixin;

import com.research.client.core.ModuleManager;
import com.research.client.module.Reach;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "entityInteractionRange", at = @At("HEAD"), cancellable = true)
    private void rc$reach(CallbackInfoReturnable<Double> cir) {
        Reach r = ModuleManager.get(Reach.class);
        if (r == null || !r.isEnabled() || !ModuleManager.active()) return;
        if ((Object) this == Minecraft.getInstance().player) cir.setReturnValue(r.distance());
    }
}
