package com.marrybye.retromcrenewed.mixins.early.movement.client;

import net.minecraft.client.renderer.ItemRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @ModifyArg(
        method = "renderWarpedTextureOverlay",
        at = @At(value = "INVOKE", target = "org/lwjgl/opengl/GL11.glColor4f(FFFF)V", ordinal = 0, remap = false),
        index = 3)
    private float replaceOpacity(float originalOpacity) {
        if (OceanConfig.newWaterColors) return 0.1f;
        else return originalOpacity;
    }
}
