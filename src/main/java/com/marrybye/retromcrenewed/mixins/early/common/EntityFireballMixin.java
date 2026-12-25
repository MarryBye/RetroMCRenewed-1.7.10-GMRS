package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.block.ProjectileHits;

@Mixin(EntityFireball.class)
public class EntityFireballMixin {

    @WrapOperation(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/EntityFireball;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
    private void common$hitBlock(EntityFireball self, MovingObjectPosition hit, Operation<Void> original) {
        ProjectileHits.hit(self, hit);
        original.call(self, hit);
    }
}
