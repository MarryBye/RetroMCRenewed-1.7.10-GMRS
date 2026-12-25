package com.marrybye.retromcrenewed.mixins.early.nature;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;

/** Cacti of 26.4 flower halfway to their next block. Those of three blocks go on ageing for that. */
@Mixin(BlockCactus.class)
public abstract class BlockCactusMixin {

    @Inject(method = "updateTick", at = @At("HEAD"))
    private void nature$flower(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!NatureConfig.generatePlants || !world.isAirBlock(x, y + 1, z)) return;
        Block cactus = (Block) (Object) this;
        int height = 1;
        while (height < 3 && world.getBlock(x, y - height, z) == cactus) height++;
        int age = world.getBlockMetadata(x, y, z);
        if (age == 8 && random.nextDouble() <= (height >= 3 ? 0.25D : 0.1D))
            world.setBlock(x, y + 1, z, NatureBlocks.cactusFlower);
        if (height >= 3 && age < 15) world.setBlockMetadataWithNotify(x, y, z, age + 1, 4);
    }
}
