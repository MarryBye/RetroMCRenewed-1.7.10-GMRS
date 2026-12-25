package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.commands.client.ClientCamera;

/** The view of a watched entity comes from its eyes and turns with its head. 1.7.10 takes every camera for a player. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    @Shadow
    @Final
    private Minecraft mc;

    @ModifyExpressionValue(method = "orientCamera", at = @At(value = "CONSTANT", args = "floatValue=1.62F"))
    private float commands$eyes(float height) {
        EntityLivingBase camera = this.mc.renderViewEntity;
        return ClientCamera.isWatched(camera) && !(camera instanceof EntityPlayer) ? camera.getEyeHeight() : height;
    }

    @ModifyExpressionValue(
        method = "orientCamera",
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;rotationYaw:F"))
    private float commands$head(float yaw, @Local EntityLivingBase camera) {
        return ClientCamera.isWatched(camera) ? camera.rotationYawHead : yaw;
    }

    @ModifyExpressionValue(
        method = "orientCamera",
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;prevRotationYaw:F"))
    private float commands$previousHead(float yaw, @Local EntityLivingBase camera) {
        return ClientCamera.isWatched(camera) ? camera.prevRotationYawHead : yaw;
    }
}
