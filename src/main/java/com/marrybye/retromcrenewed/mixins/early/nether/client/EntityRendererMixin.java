package com.marrybye.retromcrenewed.mixins.early.nether.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.nether.client.NetherClientModule;

/** The attribute camera_distance: from behind one sees the whole happy ghast that carries one. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @ModifyExpressionValue(
        method = "orientCamera",
        at = { @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/EntityRenderer;thirdPersonDistance:F"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/EntityRenderer;thirdPersonDistanceTemp:F") })
    private float nether$zoomOut(float distance) {
        return Math.max(distance, NetherClientModule.getCameraDistance(Minecraft.getMinecraft().renderViewEntity));
    }
}
