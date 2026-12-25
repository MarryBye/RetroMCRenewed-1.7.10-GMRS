package com.marrybye.retromcrenewed.mixins.early.redstone;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockObserver;

/**
 * Tells observers about changes. The neighbour updates of 1.7.10 leave out many of them, for example plants that grow.
 */
@Mixin(World.class)
public class WorldMixin {

    @Shadow
    public boolean isRemote;

    @Inject(method = "markAndNotifyBlock", at = @At("RETURN"), remap = false)
    private void redstone$observeBlock(int x, int y, int z, Chunk chunk, Block old, Block block, int flags,
        CallbackInfo ci) {
        if (this.isRemote || chunk == null) return;
        World world = (World) (Object) this;
        if (old == Blocks.piston_extension && block instanceof BlockObserver observer) observer.start(world, x, y, z);
        BlockObserver.onChanged(world, chunk, x, y, z);
    }

    @ModifyExpressionValue(
        method = "setBlockMetadataWithNotify",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;setBlockMetadata(IIII)Z"))
    private boolean redstone$observeMetadata(boolean changed, @Local Chunk chunk,
        @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y,
        @Local(argsOnly = true, ordinal = 2) int z) {
        if (changed && !this.isRemote) BlockObserver.onChanged((World) (Object) this, chunk, x, y, z);
        return changed;
    }
}
