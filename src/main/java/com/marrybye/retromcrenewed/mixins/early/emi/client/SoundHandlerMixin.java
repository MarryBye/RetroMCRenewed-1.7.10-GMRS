package com.marrybye.retromcrenewed.mixins.early.emi.client;

import net.minecraft.client.audio.SoundHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadManager;

/**
 * Tools of GregTech make a sound when they are asked what is left of them in a recipe. In the thread that reads the
 * recipes this would crash the game, which plays its sounds at the same time.
 */
@Mixin(SoundHandler.class)
public class SoundHandlerMixin {

    @Inject(method = { "playSound", "playDelayedSound" }, at = @At("HEAD"), cancellable = true)
    private void emi$staySilent(CallbackInfo ci) {
        if (EmiReloadManager.isReloadThread()) ci.cancel();
    }
}
