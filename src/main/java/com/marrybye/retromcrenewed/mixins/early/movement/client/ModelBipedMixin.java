package com.marrybye.retromcrenewed.mixins.early.movement.client;

import javax.annotation.Nonnull;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;
import com.marrybye.retromcrenewed.modules.movement.client.SwimAnimation;
import com.marrybye.retromcrenewed.modules.movement.client.model.IModelBipedSwimming;

@SuppressWarnings("unused")
@Mixin(ModelBiped.class)
public abstract class ModelBipedMixin extends ModelBase implements IModelBipedSwimming {

    @Shadow
    public ModelRenderer bipedHead;
    @Shadow
    public ModelRenderer bipedHeadwear;
    @Unique
    public float aqua$swimAnimation;

    @WrapOperation(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBiped;setRotationAngles(FFFFFFLnet/minecraft/entity/Entity;)V"))
    public void aqua$setRotationAngles(ModelBiped modelBiped, float limbSwing, float limbSwingAmount, float ageInTicks,
        float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn, Operation<Void> original) {
        original.call(modelBiped, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);
        if (entityIn instanceof IPlayerResizeable) {
            boolean flag1 = ((IPlayerResizeable) entityIn).isActuallySwimming();
            if (this.aqua$swimAnimation > 0.0F) {
                // Use the head angle produced by the vanilla call (derived from the current headPitch) instead of the
                // stale bipedHead.rotateAngleX value from the previous frame.
                float currentHeadX = this.bipedHead.rotateAngleX;
                float targetHeadX = flag1 ? -((float) Math.PI / 4F) : currentHeadX;
                float blended = SwimAnimation.rotLerpRad(this.aqua$swimAnimation, currentHeadX, targetHeadX);
                this.bipedHead.rotateAngleX = blended;
                if (this.bipedHeadwear != null) this.bipedHeadwear.rotateAngleX = blended;
            }
        }
    }

    @Override
    public void setLivingAnimations(@Nonnull EntityLivingBase entitylivingbaseIn, float limbSwing,
        float limbSwingAmount, float partialTickTime) {
        super.setLivingAnimations(entitylivingbaseIn, limbSwing, limbSwingAmount, partialTickTime);
        if (entitylivingbaseIn instanceof IPlayerResizeable) {
            this.aqua$swimAnimation = ((IPlayerResizeable) entitylivingbaseIn).getSwimAnimation(partialTickTime);
        } else {
            this.aqua$swimAnimation = 0.0F;
        }
    }

    @Override
    public void setSwimAnimation(float aqua$swimAnimation) {
        this.aqua$swimAnimation = aqua$swimAnimation;
    }

    @Override
    public float getSwimAnimation() {
        return this.aqua$swimAnimation;
    }
}
