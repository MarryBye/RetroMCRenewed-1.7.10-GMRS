package com.marrybye.retromcrenewed.mixins.early.end.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.end.client.CrystalBeam;
import com.marrybye.retromcrenewed.modules.end.dragon.IModernCrystal;

@Mixin(RenderEnderCrystal.class)
public abstract class RenderEnderCrystalMixin {

    @Unique
    private final ModelBase end$withoutBottom = new ModelEnderCrystal(0, false);

    @WrapOperation(
        method = "doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"))
    private void end$hideBottom(ModelBase model, Entity crystal, float swing, float swingAmount, float age, float yaw,
        float pitch, float scale, Operation<Void> original) {
        ModelBase shown = ((IModernCrystal) crystal).showsBottom() ? model : this.end$withoutBottom;
        original.call(shown, crystal, swing, swingAmount, age, yaw, pitch, scale);
    }

    @Inject(method = "doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V", at = @At("TAIL"))
    private void end$drawBeam(EntityEnderCrystal crystal, double x, double y, double z, float yaw, float partialTicks,
        CallbackInfo ci) {
        CrystalBeam.drawToTarget(crystal, x, y, z, partialTicks);
    }
}
