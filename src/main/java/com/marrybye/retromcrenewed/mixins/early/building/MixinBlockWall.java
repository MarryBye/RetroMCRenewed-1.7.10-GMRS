package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.block.BlockWall;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.building.WoodenBlocks;

/** Connects walls of different stones, and walls with gates of all woods. */
@Mixin(BlockWall.class)
public abstract class MixinBlockWall {

    @Inject(method = "canConnectWallTo", at = @At("HEAD"), cancellable = true)
    private void village$connectAllWalls(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (WoodenBlocks.connectsToWall(world.getBlock(x, y, z))) {
            cir.setReturnValue(true);
        }
    }
}
