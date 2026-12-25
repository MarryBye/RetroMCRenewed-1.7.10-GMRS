package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderFish;
import net.minecraft.entity.projectile.EntityFishHook;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.offhand.client.OffhandLayer;

/** The line begins at the hand with the rod. */
@Mixin(RenderFish.class)
public class RenderFishMixin {

    /** First person: to the side of the eyes. */
    @ModifyExpressionValue(
        method = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V",
        at = @At(value = "CONSTANT", args = "doubleValue=-0.5D"))
    private double offhand$mirrorView(double side, @Local(argsOnly = true) EntityFishHook hook) {
        return offhand$isLeft(hook) ? -side : side;
    }

    /** Third person: to the side of the body. */
    @ModifyExpressionValue(
        method = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V",
        at = @At(value = "CONSTANT", args = "doubleValue=0.35D"))
    private double offhand$mirrorBody(double side, @Local(argsOnly = true) EntityFishHook hook) {
        return offhand$isLeft(hook) ? -side : side;
    }

    private static boolean offhand$isLeft(EntityFishHook hook) {
        return hook.field_146042_b instanceof AbstractClientPlayer player && !OffhandLayer.hasRod(player);
    }
}
