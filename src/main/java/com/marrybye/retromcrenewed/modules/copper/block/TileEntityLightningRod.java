package com.marrybye.retromcrenewed.modules.copper.block;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Only marks the place of a {@link BlockLightningRod}. */
public class TileEntityLightningRod extends TileEntity {

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public boolean shouldRefresh(Block before, Block after, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return before != after;
    }
}
