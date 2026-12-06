package com.research.client.mixin;

import com.research.client.core.ModuleManager;
import com.research.client.module.Criticals;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class GameModeMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void rc$crit(Player player, Entity target, CallbackInfo ci) {
        Criticals c = ModuleManager.get(Criticals.class);
        if (c != null && c.isEnabled() && ModuleManager.active()) c.apply();
    }
}
