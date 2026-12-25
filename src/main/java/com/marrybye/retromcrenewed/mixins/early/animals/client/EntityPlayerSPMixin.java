package com.marrybye.retromcrenewed.mixins.early.animals.client;

import net.minecraft.client.entity.EntityPlayerSP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;

@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin {

    /** The bar only fills again when the camel has had its rest. */
    @ModifyExpressionValue(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isRidingHorse()Z"))
    private boolean animals$canCharge(boolean isRiding) {
        return isRiding && !(((EntityPlayerSP) (Object) this).ridingEntity instanceof EntityCamel camel
            && camel.getDashCooldown() > 0);
    }
}
