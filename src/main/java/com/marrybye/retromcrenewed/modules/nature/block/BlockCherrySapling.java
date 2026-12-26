package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.nature.world.CherryTree;

public class BlockCherrySapling extends BlockModernSapling {

    public BlockCherrySapling() {
        super("cherry_sapling", new ModernSound("cherry_sapling"));
    }

    @Override
    protected WorldGenAbstractTree createTree(World world, Random random, int x, int y, int z) {
        return new CherryTree(true, isNearFlowers(world, x, y, z));
    }
}
