package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.Soils;

/** What the features tree and fallen_tree of 26.4 have in common. */
public abstract class ModernTree extends WorldGenAbstractTree {

    static final int AXIS_X = 4;
    static final int AXIS_Z = 8;
    protected static final ForgeDirection[] SIDES = { ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH,
        ForgeDirection.WEST };

    protected final int flags;
    private final String log;
    protected World world;
    protected Random random;

    protected ModernTree(boolean notify, String log) {
        super(notify);
        this.flags = notify ? 3 : 2;
        this.log = log;
    }

    static int getAxis(ForgeDirection side) {
        return side.offsetX != 0 ? AXIS_X : AXIS_Z;
    }

    protected boolean canGrowOn(int x, int y, int z) {
        return Soils.supportsPlants(this.world, x, y, z, this.world.getBlock(x, y, z));
    }

    /** The minimum_size of the features: a column of three blocks around everything but the foot. */
    boolean hasRoom(int x, int y, int z, int height) {
        for (int i = 0; i <= height + 1; i++) {
            int radius = i == 0 ? 0 : 2;
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                Block block = this.world.getBlock(x + dx, y + i, z + dz);
                if (!this.isFree(x + dx, y + i, z + dz) && !block.isWood(this.world, x + dx, y + i, z + dz))
                    return false;
            }
        }
        return true;
    }

    protected boolean isFree(int x, int y, int z) {
        Block block = this.world.getBlock(x, y, z);
        Material material = block.getMaterial();
        return block.isAir(this.world, x, y, z) || block.isLeaves(this.world, x, y, z)
            || material == Material.vine
            || material == Material.plants
            || material == Material.water
            || block == Blocks.snow_layer;
    }

    protected boolean placeLog(int x, int y, int z, int axis) {
        if (!this.isFree(x, y, z)) return false;
        this.world.setBlock(x, y, z, NatureBlocks.findBlock(this.log), axis, this.flags);
        return true;
    }
}
