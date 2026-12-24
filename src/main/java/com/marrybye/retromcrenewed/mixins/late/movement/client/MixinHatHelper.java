package com.marrybye.retromcrenewed.mixins.late.movement.client;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;
import com.marrybye.retromcrenewed.modules.movement.MovementConfig;

/** Hides the hat of a swimming player, which the Hats mod would draw where the head is while standing. */
@Pseudo
@Mixin(targets = "hats.api.RenderOnEntityHelper", remap = false)
public abstract class MixinHatHelper {

    @Inject(method = "getHatScale", at = @At("HEAD"), cancellable = true, remap = false)
    private void aqua$hideWhileSwimming(EntityLivingBase entity, CallbackInfoReturnable<Float> cir) {
        if (MovementConfig.hatsIntegration && entity instanceof IPlayerResizeable player
            && player.getSwimAnimation(1.0F) > 0.0F) {
            cir.setReturnValue(0.0F);
        }
    }
}
