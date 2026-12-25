package com.marrybye.retromcrenewed.mixins.early.redstone;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.marrybye.retromcrenewed.modules.redstone.piston.StickyPistons;

@Mixin(BlockPistonBase.class)
public class BlockPistonBaseMixin {

    @Shadow
    @Final
    private boolean isSticky;

    @Inject(method = "canExtend", at = @At("HEAD"), cancellable = true)
    private static void redstone$canExtend(World world, int x, int y, int z, int facing,
        CallbackInfoReturnable<Boolean> cir) {
        if (StickyPistons.isStickyLine(world, x, y, z, facing))
            cir.setReturnValue(StickyPistons.canExtend(world, x, y, z, facing));
    }

    @Inject(method = "tryExtend", at = @At("HEAD"), cancellable = true)
    private void redstone$extend(World world, int x, int y, int z, int facing, CallbackInfoReturnable<Boolean> cir) {
        if (StickyPistons.isStickyLine(world, x, y, z, facing))
            cir.setReturnValue(StickyPistons.move(world, x, y, z, facing, true, this.isSticky));
    }

    /** The question whether a sticky piston can pull the block two places in front of it. */
    @WrapOperation(
        method = "onBlockEventReceived",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockPistonBase;canPushBlock(Lnet/minecraft/block/Block;Lnet/minecraft/world/World;IIIZ)Z"))
    private boolean redstone$pull(Block block, World world, int blockX, int blockY, int blockZ, boolean destroy,
        Operation<Boolean> original, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z,
        @Local(argsOnly = true, ordinal = 4) int facing, @Share("pulled") LocalBooleanRef pulled) {
        if (StickyPistons.isOnlyPushed(block)) return false;
        if (!StickyPistons.isSticky(block)) return original.call(block, world, blockX, blockY, blockZ, destroy);
        pulled.set(StickyPistons.move(world, x, y, z, facing, false, true));
        return false;
    }

    /** Nothing was pulled in 1.7.10, so it removes the head, where a block of ours may be on its way. */
    @WrapOperation(
        method = "onBlockEventReceived",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockToAir(III)Z"))
    private boolean redstone$keepPulled(World world, int x, int y, int z, Operation<Boolean> original,
        @Share("pulled") LocalBooleanRef pulled) {
        return !pulled.get() && original.call(world, x, y, z);
    }
}
