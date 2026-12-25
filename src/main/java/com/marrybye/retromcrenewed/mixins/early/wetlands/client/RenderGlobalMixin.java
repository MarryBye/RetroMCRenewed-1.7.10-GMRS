package com.marrybye.retromcrenewed.mixins.early.wetlands.client;

import net.minecraft.client.renderer.RenderGlobal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.wetlands.client.WetlandsClientModule;

/**
 * Vanilla only calls {@code setGraphicsLevel} for the two built-in leaf blocks, so modded leaves keep the fast-mode
 * default forever. Mirror the current fancy-graphics setting every time renderers are reloaded.
 */
@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {

    @Inject(method = "loadRenderers", at = @At("HEAD"))
    private void aqua$updateModdedLeafGraphics(CallbackInfo ci) {
        WetlandsClientModule.updateLeafGraphics();
    }
}
