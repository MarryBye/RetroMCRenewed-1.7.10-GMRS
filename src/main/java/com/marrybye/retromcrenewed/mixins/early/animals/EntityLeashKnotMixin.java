package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.leash.Leashes;

@Mixin(EntityLeashKnot.class)
public abstract class EntityLeashKnotMixin {

    @Inject(method = "onBroken", at = @At("HEAD"))
    private void animals$playSound(Entity breaker, CallbackInfo ci) {
        if (Leashes.isEnabled()) ((Entity) (Object) this).playSound(Leashes.UNTIED, 1, 1);
    }
}
