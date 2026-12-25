package com.marrybye.retromcrenewed.mixins.early.trims.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.trims.client.TrimRenderer;

@Mixin(RendererLivingEntity.class)
public abstract class RendererLivingEntityMixin {

    @Unique
    private Runnable trims$model;

    @WrapOperation(
        method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I"))
    private int trims$startLayer(RendererLivingEntity renderer, EntityLivingBase entity, int pass, float partialTicks,
        Operation<Integer> original) {
        TrimRenderer.reset();
        return original.call(renderer, entity, pass, partialTicks);
    }

    @WrapOperation(
        method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V",
            ordinal = 0))
    private void trims$remember(ModelBase model, Entity entity, float swing, float amount, float age, float yaw,
        float pitch, float scale, Operation<Void> original) {
        original.call(model, entity, swing, amount, age, yaw, pitch, scale);
        this.trims$model = () -> original.call(model, entity, swing, amount, age, yaw, pitch, scale);
    }

    /** After the armour and its dyed parts, before the glint of enchantments. */
    @ModifyConstant(
        method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
        constant = @Constant(intValue = 15, ordinal = 0))
    private int trims$draw(int glint) {
        if (this.trims$model != null) TrimRenderer.draw(this.trims$model);
        this.trims$model = null;
        return glint;
    }
}
