package com.marrybye.retromcrenewed.mixins.early.spears.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.spears.client.SpearAnimation;

@Mixin(ModelZombie.class)
public abstract class ModelZombieMixin {

    /** Zombies with a spear do not stretch out their arms. */
    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void spears$hold(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity, CallbackInfo ci) {
        SpearAnimation.poseMob((ModelBiped) (Object) this, entity, limbSwing, limbSwingAmount, age);
    }
}
