package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.event.terraingen.TerrainGen;

import com.marrybye.retromcrenewed.modules.nature.block.BlockModernSapling;
import com.marrybye.retromcrenewed.modules.pale.world.PaleOakTree;

/** Like the dark oak it only grows from four saplings. */
public class BlockPaleSapling extends BlockModernSapling {

    private static final int READY = 1;

    public BlockPaleSapling() {
        super("pale_oak_sapling", soundTypeGrass);
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) != READY) {
            world.setBlockMetadataWithNotify(x, y, z, READY, 4);
            return;
        }
        for (int dx = 0; dx >= -1; dx--) for (int dz = 0; dz >= -1; dz--) {
            if (!this.isSquare(world, x + dx, y, z + dz)) continue;
            if (!TerrainGen.saplingGrowTree(world, random, x, y, z)) return;
            this.fill(world, x + dx, y, z + dz, false);
            if (!this.createTree(world, random, x, y, z)
                .generate(world, random, x + dx, y, z + dz)) this.fill(world, x + dx, y, z + dz, true);
            return;
        }
    }

    private boolean isSquare(World world, int x, int y, int z) {
        for (int i = 0; i < 4; i++) if (world.getBlock(x + (i & 1), y, z + (i >> 1)) != this) return false;
        return true;
    }

    private void fill(World world, int x, int y, int z, boolean saplings) {
        for (int i = 0; i < 4; i++)
            world.setBlock(x + (i & 1), y, z + (i >> 1), saplings ? this : Blocks.air, saplings ? READY : 0, 4);
    }

    @Override
    protected WorldGenAbstractTree createTree(World world, Random random, int x, int y, int z) {
        return PaleOakTree.grown();
    }
}
