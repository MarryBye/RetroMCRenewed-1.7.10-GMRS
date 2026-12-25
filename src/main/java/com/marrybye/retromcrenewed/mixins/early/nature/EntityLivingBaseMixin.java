package com.marrybye.retromcrenewed.mixins.early.nature;

import net.minecraft.entity.EntityLivingBase;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.nature.block.BlockScaffolding;

/** Climbing in scaffolding, which has no walls to climb on. */
@Mixin(EntityLivingBase.class)
public class EntityLivingBaseMixin {

    @Shadow
    protected boolean isJumping;

    /** Who sneaks does not hold on to it, but goes down. */
    @ModifyExpressionValue(
        method = "moveEntityWithHeading",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isSneaking()Z"))
    private boolean nature$goDown(boolean sneaking) {
        return sneaking && !BlockScaffolding.contains((EntityLivingBase) (Object) this);
    }

    /** The third place is the one of ladders, after water and lava. */
    @ModifyExpressionValue(
        method = "moveEntityWithHeading",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/entity/EntityLivingBase;isCollidedHorizontally:Z",
            ordinal = 2))
    private boolean nature$goUp(boolean collided) {
        return collided || this.isJumping && BlockScaffolding.contains((EntityLivingBase) (Object) this);
    }
}
