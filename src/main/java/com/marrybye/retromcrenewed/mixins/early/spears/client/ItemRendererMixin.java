package com.marrybye.retromcrenewed.mixins.early.spears.client;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Shadow
    private ItemStack itemToRender;

    /** Spears are not swung, their renderer draws the stab. */
    @WrapOperation(
        method = "renderItemInFirstPerson",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getSwingProgress(F)F"))
    private float spears$keepStill(EntityClientPlayerMP player, float partialTicks, Operation<Float> original) {
        return ItemSpear.of(this.itemToRender) != null ? 0 : original.call(player, partialTicks);
    }
}
