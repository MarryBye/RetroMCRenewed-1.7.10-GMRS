package com.marrybye.retromcrenewed.mixins.early.nature.client;

import net.minecraft.client.renderer.ItemRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nature.client.Scope;

/** ItemInHandRenderer: no hands behind a spyglass. Shader mods draw them without the event of Forge. */
@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @Inject(method = "renderItemInFirstPerson", at = @At("HEAD"), cancellable = true)
    private void nature$hide(float partialTicks, CallbackInfo ci) {
        if (Scope.isActive()) ci.cancel();
    }
}
