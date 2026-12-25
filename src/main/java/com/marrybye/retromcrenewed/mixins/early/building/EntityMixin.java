package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.entity.Entity;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.building.BouncyBeds;

@Mixin(Entity.class)
public class EntityMixin {

    /** The second place where the vertical speed is lost is the collision; the first one are cobwebs. */
    @WrapOperation(
        method = "moveEntity",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;motionY:D",
            opcode = Opcodes.PUTFIELD,
            ordinal = 1))
    private void building$bounce(Entity entity, double motion, Operation<Void> original,
        @Local(argsOnly = true, ordinal = 1) double moved) {
        original.call(entity, entity.motionY < 0 ? BouncyBeds.bounce(entity, entity.motionY, moved) : motion);
    }
}
