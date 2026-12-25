package com.marrybye.retromcrenewed.mixins.early.end.client;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.end.client.EndFlash;

/** A flash lights the End with its sky_light_color #ac60cd. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @ModifyExpressionValue(method = "updateLightmap", at = @At(value = "CONSTANT", args = "floatValue=0.22F"))
    private float end$flashRed(float ambient, @Local(argsOnly = true) float partialTicks) {
        return ambient + EndFlash.getLight(partialTicks) * 0xAC / 255;
    }

    @ModifyExpressionValue(method = "updateLightmap", at = @At(value = "CONSTANT", args = "floatValue=0.28F"))
    private float end$flashGreen(float ambient, @Local(argsOnly = true) float partialTicks) {
        return ambient + EndFlash.getLight(partialTicks) * 0x60 / 255;
    }

    @ModifyExpressionValue(method = "updateLightmap", at = @At(value = "CONSTANT", args = "floatValue=0.25F"))
    private float end$flashBlue(float ambient, @Local(argsOnly = true) float partialTicks) {
        return ambient + EndFlash.getLight(partialTicks) * 0xCD / 255;
    }
}
