package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;

/** Chorus flowers break when something hits them. */
@Mixin(EntityThrowable.class)
public abstract class EntityThrowableMixin extends Entity {

    private EntityThrowableMixin(World world) {
        super(world);
    }

    @WrapOperation(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/EntityThrowable;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
    private void end$hitFlower(EntityThrowable self, MovingObjectPosition hit, Operation<Void> original) {
        if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            && this.worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ) == EndBlocks.chorusFlower) {
            EndBlocks.chorusFlower.onEntityCollidedWithBlock(this.worldObj, hit.blockX, hit.blockY, hit.blockZ, self);
        }
        original.call(self, hit);
    }
}
