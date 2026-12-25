package com.marrybye.retromcrenewed.mixins.early.depths;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.feature.WorldGenLiquids;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernStone;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.depths.DepthsBlocks;

/** The {@code valid_blocks} of 26.4 springs: they also come out of deepslate, tuff, calcite, granite and the like. */
@Mixin(WorldGenLiquids.class)
public class WorldGenLiquidsMixin {

    @ModifyExpressionValue(
        method = "generate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block depths$asStone(Block block) {
        return block == DepthsBlocks.deepslate || block == CaveBlocks.tuff
            || block == CaveBlocks.calcite
            || block instanceof BlockModernStone ? Blocks.stone : block;
    }
}
