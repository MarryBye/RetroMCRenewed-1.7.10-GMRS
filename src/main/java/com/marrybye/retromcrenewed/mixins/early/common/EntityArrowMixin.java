package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.block.ProjectileHits;

@Mixin(EntityArrow.class)
public class EntityArrowMixin {

    @Inject(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityArrow;setIsCritical(Z)V"))
    private void common$hitBlock(CallbackInfo ci, @Local MovingObjectPosition hit) {
        ProjectileHits.hit((EntityArrow) (Object) this, hit);
    }
}
