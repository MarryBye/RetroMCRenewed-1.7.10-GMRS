package com.marrybye.retromcrenewed.mixins.early.end.client;

import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityModernDragon;

/** Bends the neck of the dragon while it lands and sits. */
@Mixin(ModelDragon.class)
public abstract class ModelDragonMixin {

    @Shadow
    private ModelRenderer head;

    @ModifyExpressionValue(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/boss/EntityDragon;getMovementOffsets(IF)[D",
            ordinal = 4))
    private double[] end$bendNeck(double[] offsets, @Local(argsOnly = true) Entity entity,
        @Local(ordinal = 0) double[] body, @Local(ordinal = 0) int part) {
        if (!(entity instanceof EntityModernDragon dragon)) return offsets;
        return new double[] { offsets[0], body[1] + dragon.getNeckBend(part, body[1], offsets[1]), offsets[2] };
    }

    @ModifyExpressionValue(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/boss/EntityDragon;getMovementOffsets(IF)[D",
            ordinal = 5))
    private double[] end$bendHead(double[] offsets, @Local(argsOnly = true) Entity entity) {
        this.head.rotateAngleX = entity instanceof EntityModernDragon dragon
            ? dragon.getNeckBend(6, 0, 0) * (float) Math.PI / 180 * 1.5F * 5
            : 0;
        return offsets;
    }
}
