package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import com.marrybye.retromcrenewed.modules.nature.world.PoplarTree;

/** It grows into a poplar of any colour. */
public class BlockPoplarSapling extends BlockModernSapling {

    public BlockPoplarSapling() {
        super("poplar_sapling", soundTypeGrass);
    }

    @Override
    protected WorldGenAbstractTree createTree(World world, Random random, int x, int y, int z) {
        return new PoplarTree(true, random.nextInt(BlockPoplarLeaves.NAMES.length), false);
    }
}
