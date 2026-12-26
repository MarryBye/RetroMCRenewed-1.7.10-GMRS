package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.render.look.MobLook;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;

/** Draws the {@link MobLook} of a mob instead of the model, the passes and the equipment of its renderer. */
@Mixin(RendererLivingEntity.class)
public abstract class RendererLivingEntityMixin {

    private static final String DRAW = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V";
    private static final String OWNER = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;";

    @Shadow
    protected ModelBase mainModel;

    @Unique
    private MobLook<?> common$look;
    @Unique
    private ModelBase common$ownModel;

    @Inject(method = DRAW, at = @At("HEAD"))
    private void common$begin(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks,
        CallbackInfo ci) {
        this.common$look = MobLooks.find((RendererLivingEntity) (Object) this, entity);
        if (this.common$look == null) return;
        this.common$ownModel = this.mainModel;
        this.mainModel = this.common$look.getModel();
    }

    @Inject(method = DRAW, at = @At("RETURN"))
    private void common$end(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks,
        CallbackInfo ci) {
        if (this.common$look == null) return;
        this.common$look = null;
        this.mainModel = this.common$ownModel;
    }

    @WrapOperation(
        method = DRAW,
        at = @At(value = "INVOKE", target = OWNER + "renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V"))
    private void common$drawModel(RendererLivingEntity renderer, EntityLivingBase entity, float swing, float amount,
        float age, float yaw, float pitch, float scale, Operation<Void> original) {
        if (this.common$look == null) original.call(renderer, entity, swing, amount, age, yaw, pitch, scale);
        else this.common$look.render(entity, swing, amount, age, yaw, pitch, scale);
        MobLooks.renderLayers(renderer, this.mainModel, entity, swing, amount, age, yaw, pitch, scale);
    }

    /** The models of 26.4 already have their size. */
    @WrapOperation(
        method = DRAW,
        at = @At(value = "INVOKE", target = OWNER + "preRenderCallback(Lnet/minecraft/entity/EntityLivingBase;F)V"))
    private void common$scale(RendererLivingEntity renderer, EntityLivingBase entity, float partialTicks,
        Operation<Void> original) {
        if (this.common$look == null) original.call(renderer, entity, partialTicks);
    }

    @WrapOperation(
        method = DRAW,
        at = { @At(value = "INVOKE", target = OWNER + "shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I"),
            @At(value = "INVOKE", target = OWNER + "inheritRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I") })
    private int common$drawPass(RendererLivingEntity renderer, EntityLivingBase entity, int pass, float partialTicks,
        Operation<Integer> original) {
        return this.common$look == null ? original.call(renderer, entity, pass, partialTicks) : -1;
    }

    @WrapOperation(
        method = DRAW,
        at = @At(value = "INVOKE", target = OWNER + "renderEquippedItems(Lnet/minecraft/entity/EntityLivingBase;F)V"))
    private void common$drawEquipment(RendererLivingEntity renderer, EntityLivingBase entity, float partialTicks,
        Operation<Void> original) {
        if (this.common$look == null) original.call(renderer, entity, partialTicks);
        else this.common$look.renderEquipment(entity);
    }
}
