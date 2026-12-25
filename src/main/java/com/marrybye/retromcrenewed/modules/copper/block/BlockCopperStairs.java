package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernStairs;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

public class BlockCopperStairs extends BlockModernStairs {

    public BlockCopperStairs(Block full, int state) {
        super(CopperFamily.getName("cut_copper_stairs", state), new ModernBlocks.Variant(full, state));
        this.setTickRandomly(state < CopperFamily.OXIDIZED);
        this.setHarvestLevel("pickaxe", 1);
    }

    /** Stairs of 1.7.10 let their full block do this. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }
}
