package com.marrybye.retromcrenewed.mixins.early.trims.client;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.trims.client.TrimRenderer;

@Mixin(RenderBiped.class)
public abstract class RenderBipedMixin {

    @Inject(method = "getArmorResource", at = @At("RETURN"), remap = false)
    private static void trims$onArmor(Entity entity, ItemStack stack, int slot, String type,
        CallbackInfoReturnable<ResourceLocation> cir) {
        if (type == null) TrimRenderer.onArmor(entity, stack, slot, cir.getReturnValue());
    }
}
