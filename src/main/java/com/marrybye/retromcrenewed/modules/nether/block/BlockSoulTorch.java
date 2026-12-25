package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.block.BlockFlameTorch;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;

public class BlockSoulTorch extends BlockFlameTorch {

    public BlockSoulTorch() {
        super("soul_torch", 10);
    }

    @Override
    protected void showFlame(World world, double x, double y, double z) {
        NetherModule.get()
            .showSoulFlame(world, x, y, z);
    }
}
