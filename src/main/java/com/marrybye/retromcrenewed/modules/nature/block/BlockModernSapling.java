package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;

import net.minecraft.block.IGrowable;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.event.terraingen.TerrainGen;

import com.marrybye.retromcrenewed.modules.animals.BeeFlowers;

/** Saplings of the trees of 26.4. */
public abstract class BlockModernSapling extends BlockNaturePlant implements IGrowable {

    private static final int READY = 1;

    protected BlockModernSapling(String name, SoundType sound) {
        super(name, sound, 12, 12, 0);
        this.setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.getBlockLightValue(x, y + 1, z) >= 9 && random.nextInt(7) == 0)
            this.func_149853_b(world, random, x, y, z);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        return true;
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return random.nextFloat() < 0.45F;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) != READY) {
            world.setBlockMetadataWithNotify(x, y, z, READY, 4);
            return;
        }
        if (!TerrainGen.saplingGrowTree(world, random, x, y, z)) return;
        WorldGenAbstractTree tree = this.createTree(world, random, x, y, z);
        world.setBlock(x, y, z, Blocks.air, 0, 4);
        if (!tree.generate(world, random, x, y, z)) world.setBlock(x, y, z, this, READY, 4);
    }

    protected abstract WorldGenAbstractTree createTree(World world, Random random, int x, int y, int z);

    protected static boolean isNearFlowers(World world, int x, int y, int z) {
        for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++)
            for (int dz = -2; dz <= 2; dz++) if (BeeFlowers.isFlower(world, x + dx, y + dy, z + dz)) return true;
        return false;
    }
}
