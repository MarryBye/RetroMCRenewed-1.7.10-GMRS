package com.marrybye.retromcrenewed.mixins.early.potions.client;

import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.potions.Arrows;

@Mixin(RenderArrow.class)
public abstract class RenderArrowMixin {

    @Unique
    private static final ResourceLocation TIPPED = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/projectiles/arrow_tipped.png");
    @Unique
    private static final ResourceLocation SPECTRAL = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/projectiles/arrow_spectral.png");

    @Inject(
        method = "getEntityTexture(Lnet/minecraft/entity/projectile/EntityArrow;)Lnet/minecraft/util/ResourceLocation;",
        at = @At("HEAD"),
        cancellable = true)
    private void potions$texture(EntityArrow arrow, CallbackInfoReturnable<ResourceLocation> cir) {
        int color = ((Arrows.Special) arrow).potions$getColor();
        if (color != Arrows.NORMAL) cir.setReturnValue(color == Arrows.SPECTRAL ? SPECTRAL : TIPPED);
    }
}
