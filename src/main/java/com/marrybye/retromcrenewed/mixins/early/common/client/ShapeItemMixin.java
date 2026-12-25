package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;

/** Stairs, fences, gates and buttons are drawn as items without asking for the texture of their damage. */
@Mixin(RenderBlocks.class)
public abstract class ShapeItemMixin {

    @WrapOperation(
        method = "renderBlockAsItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderBlocks;getBlockIconFromSide(Lnet/minecraft/block/Block;I)Lnet/minecraft/util/IIcon;"))
    private IIcon shape$getIcon(RenderBlocks renderer, Block block, int side, Operation<IIcon> original,
        @Local(argsOnly = true) int damage) {
        return block instanceof IShapeBlock ? renderer.getBlockIconFromSideAndMetadata(block, side, damage)
            : original.call(renderer, block, side);
    }
}
