package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;

/** Calls {@link BipedAnimations} for every model of this kind, so that armour follows the body. */
@Mixin(ModelBiped.class)
public abstract class ModelBipedMixin {

    @Unique
    private BipedPose common$pose;

    @Inject(method = "setRotationAngles", at = @At("HEAD"))
    private void common$before(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity, CallbackInfo ci) {
        this.common$pose = new BipedPose(
            (ModelBiped) (Object) this,
            entity,
            limbSwing,
            limbSwingAmount,
            age,
            headYaw,
            headPitch);
        BipedAnimations.before(this.common$pose);
    }

    @Inject(
        method = "setRotationAngles",
        at = @At(value = "FIELD", target = "net/minecraft/client/model/ModelBiped.onGround:F", ordinal = 0))
    private void common$beforeSwing(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity, CallbackInfo ci) {
        BipedAnimations.beforeSwing(this.common$pose);
    }

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void common$after(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity, CallbackInfo ci) {
        BipedAnimations.after(this.common$pose);
        this.common$pose = null;
    }
}
