package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.offhand.client.SecondItemRenderer;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    @Inject(
        method = "updateRenderer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;updateEquippedItem()V"))
    private void offhand$update(CallbackInfo ci) {
        SecondItemRenderer.update();
    }
}
