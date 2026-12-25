package com.marrybye.retromcrenewed.mixins.early.accessories.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.accessories.client.WornLook;

@Mixin(RenderPlayer.class)
public class RenderPlayerMixin {

    @WrapMethod(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V")
    private void accessories$dress(AbstractClientPlayer player, double x, double y, double z, float yaw,
        float partialTicks, Operation<Void> original) {
        WornLook.apply(player, () -> original.call(player, x, y, z, yaw, partialTicks));
    }
}
