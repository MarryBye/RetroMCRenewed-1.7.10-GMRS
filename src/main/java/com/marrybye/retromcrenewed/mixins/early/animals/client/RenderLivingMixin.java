package com.marrybye.retromcrenewed.mixins.early.animals.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.render.LeashRenderer;
import com.marrybye.retromcrenewed.common.leash.Leashes;

@Mixin(RenderLiving.class)
public abstract class RenderLivingMixin {

    @Inject(method = "func_110827_b", at = @At("HEAD"), cancellable = true)
    private void animals$drawLeash(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks,
        CallbackInfo ci) {
        if (!Leashes.isEnabled()) return;
        LeashRenderer.draw(entity, x, y, z, partialTicks);
        ci.cancel();
    }
}
