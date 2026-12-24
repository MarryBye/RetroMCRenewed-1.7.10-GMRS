package com.marrybye.retromcrenewed.modules.waterlogging;

import net.minecraft.block.Block;
import net.minecraft.world.World;

/** Told on the server about every changed block, after the water in the cell has been settled. */
public interface BlockChangeListener {

    void onBlockChanged(World world, int x, int y, int z, Block previous, Block block, int meta);
}
