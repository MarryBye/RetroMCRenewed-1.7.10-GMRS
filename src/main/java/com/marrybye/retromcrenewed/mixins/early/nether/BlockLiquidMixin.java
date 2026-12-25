package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

@Mixin(BlockLiquid.class)
public abstract class BlockLiquidMixin {

    @Shadow
    protected abstract void func_149799_m(World world, int x, int y, int z);

    /** LiquidBlock.shouldSpreadLiquid: lava on soul soil beside blue ice becomes basalt. */
    @Inject(method = "func_149805_n", at = @At("HEAD"), cancellable = true)
    private void nether$makeBasalt(World world, int x, int y, int z, CallbackInfo ci) {
        Block self = (Block) (Object) this;
        if (self.getMaterial() != Material.lava || world.getBlock(x, y - 1, z) != NetherBlocks.soulSoil
            || world.getBlock(x, y, z) != self
            || !NetherBlocks.touchesBlueIce(world, x, y, z)) return;
        world.setBlock(x, y, z, NetherBlocks.basalt);
        this.func_149799_m(world, x, y, z);
        ci.cancel();
    }
}
