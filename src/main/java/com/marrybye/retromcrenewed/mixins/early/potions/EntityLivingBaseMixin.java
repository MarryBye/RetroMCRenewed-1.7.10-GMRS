package com.marrybye.retromcrenewed.mixins.early.potions;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.potions.ModernEffects;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    /** Gravity outside of water and lava. */
    @ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "CONSTANT", args = "doubleValue=0.08D"))
    private double potions$gravity(double gravity) {
        return ModernEffects.getGravity((EntityLivingBase) (Object) this, gravity);
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void potions$tick(CallbackInfo ci) {
        ModernEffects.tick((EntityLivingBase) (Object) this);
    }
}
