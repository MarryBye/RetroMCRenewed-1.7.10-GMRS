package com.marrybye.retromcrenewed.modules.nether.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;

import cpw.mods.fml.common.IWorldGenerator;

/** ore_gold_nether, ore_ancient_debris_large and ore_debris_small of 26.4. */
public class NetherOres implements IWorldGenerator {

    private static final int NETHER = -1;
    private static final int HEIGHT = 128;
    private static final int GOLD_VEINS = 10;
    private static final int GOLD_SIZE = 10;

    private final WorldGenerator gold = new WorldGenMinable(
        NetherBlocks.netherGoldOre,
        0,
        GOLD_SIZE,
        Blocks.netherrack);

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (world.provider.dimensionId != NETHER) return;
        int x = chunkX * 16;
        int z = chunkZ * 16;
        for (int i = 0; NetherConfig.generateGold && i < GOLD_VEINS; ++i) {
            // It adds the 8 blocks that keep it inside of the loaded chunks by itself.
            this.gold.generate(
                world,
                random,
                x + random.nextInt(16),
                between(random, 10, HEIGHT - 1 - 10),
                z + random.nextInt(16));
        }
        if (!NetherConfig.generateAncientDebris) return;
        // A trapezoid without a plateau from 8 to 24.
        int large = 8 + random.nextInt(9) + random.nextInt(9);
        scatter(world, random, x + 8 + random.nextInt(16), large, z + 8 + random.nextInt(16), 3);
        int small = between(random, 8, HEIGHT - 1 - 8);
        scatter(world, random, x + 8 + random.nextInt(16), small, z + 8 + random.nextInt(16), 2);
    }

    private static int between(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /** ScatteredOreFeature: single blocks near each other, and only where no air touches them. */
    private static void scatter(World world, Random random, int x, int y, int z, int size) {
        int tries = random.nextInt(size + 1);
        for (int distance = 0; distance < tries; ++distance) {
            int atX = x + offset(random, distance);
            int atY = y + offset(random, distance);
            int atZ = z + offset(random, distance);
            if (world.getBlock(atX, atY, atZ) == Blocks.netherrack && !touchesAir(world, atX, atY, atZ))
                world.setBlock(atX, atY, atZ, NetherBlocks.ancientDebris, 0, 2);
        }
    }

    private static int offset(Random random, int distance) {
        return Math.round((random.nextFloat() - random.nextFloat()) * distance);
    }

    private static boolean touchesAir(World world, int x, int y, int z) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (world.isAirBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ)) return true;
        }
        return false;
    }
}
