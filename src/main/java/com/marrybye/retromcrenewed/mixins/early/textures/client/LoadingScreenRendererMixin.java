package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.textures.client.ModernMenu;

@Mixin(LoadingScreenRenderer.class)
public abstract class LoadingScreenRendererMixin {

    /** The first thing that is drawn is the dirt, the bar follows. */
    @WrapOperation(
        method = "setLoadingProgress",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()I", ordinal = 0))
    private int textures$drawMenu(Tessellator tessellator, Operation<Integer> original, @Local ScaledResolution size) {
        int drawn = original.call(tessellator);
        if (ModernMenu.isActive()) ModernMenu.drawBackground(size.getScaledWidth(), size.getScaledHeight());
        return drawn;
    }
}
