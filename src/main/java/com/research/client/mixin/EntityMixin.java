package com.research.client.mixin;

import com.research.client.core.ModuleManager;
import com.research.client.module.HitBoxes;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
    private void rc$hitbox(CallbackInfoReturnable<Float> cir) {
        HitBoxes h = ModuleManager.get(HitBoxes.class);
        if (h == null || !h.isEnabled()) return;
        Entity self = (Entity) (Object) this;
        if (self instanceof LivingEntity && self != Minecraft.getInstance().player && ModuleManager.active())
            cir.setReturnValue((float) h.expand());
    }
}
