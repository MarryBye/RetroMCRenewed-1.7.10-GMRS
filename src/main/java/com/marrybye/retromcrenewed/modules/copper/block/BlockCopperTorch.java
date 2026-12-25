package com.marrybye.retromcrenewed.modules.copper.block;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.block.BlockFlameTorch;
import com.marrybye.retromcrenewed.modules.copper.CopperModule;

public class BlockCopperTorch extends BlockFlameTorch {

    public BlockCopperTorch() {
        super("copper_torch", 14);
    }

    @Override
    protected void showFlame(World world, double x, double y, double z) {
        CopperModule.get()
            .showFlame(world, x, y, z);
    }
}
