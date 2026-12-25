package com.marrybye.retromcrenewed.mixins.early.end.client;

import net.minecraft.client.renderer.RenderGlobal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.end.client.EndFlash;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {

    @Inject(method = "renderSky(F)V", at = @At("RETURN"))
    private void end$renderFlash(float partialTicks, CallbackInfo ci) {
        EndFlash.render(partialTicks);
    }
}
