package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.block.IPlacedLook;

/** Splinters only know the metadata; the material of the block is in the world. */
@Mixin(EntityDiggingFX.class)
public class EntityDiggingFXMixin {

    /** Splinters of a hit start just outside of the block. */
    private static final double MARGIN = 0.15D;

    @WrapOperation(
        method = "<init>(Lnet/minecraft/world/World;DDDDDDLnet/minecraft/block/Block;II)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getIcon(II)Lnet/minecraft/util/IIcon;"))
    private IIcon common$splintersOfMaterial(Block block, int side, int meta, Operation<IIcon> original,
        @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 0) double x,
        @Local(argsOnly = true, ordinal = 1) double y, @Local(argsOnly = true, ordinal = 2) double z) {
        if (block instanceof IPlacedLook) {
            for (int i = -1; i < 6; i++) {
                double shift = i % 2 == 0 ? MARGIN : -MARGIN;
                int blockX = MathHelper.floor_double(i >> 1 == 0 ? x + shift : x);
                int blockY = MathHelper.floor_double(i >> 1 == 1 ? y + shift : y);
                int blockZ = MathHelper.floor_double(i >> 1 == 2 ? z + shift : z);
                if (world.getBlock(blockX, blockY, blockZ) == block) {
                    return block.getIcon(world, blockX, blockY, blockZ, side);
                }
            }
        }
        return original.call(block, side, meta);
    }
}
