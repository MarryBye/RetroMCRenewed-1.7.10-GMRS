package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.block.BlockFire;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.block.BlockSoulFire;

@Mixin(BlockFire.class)
public abstract class BlockFireMixin {

    /** BaseFireBlock.getState: however the fire was made, it turns blue on soul sand and soul soil. */
    @Inject(method = "onBlockAdded", at = @At("HEAD"), cancellable = true)
    private void nether$becomeSoulFire(World world, int x, int y, int z, CallbackInfo ci) {
        if ((Object) this != Blocks.fire || !BlockSoulFire.canBurnOn(world.getBlock(x, y - 1, z))) return;
        world.setBlock(x, y, z, NetherBlocks.soulFire, 0, 3);
        ci.cancel();
    }
}
