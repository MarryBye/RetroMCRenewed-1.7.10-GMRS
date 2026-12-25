package com.marrybye.retromcrenewed.modules.animals.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenForest;
import net.minecraft.world.biome.BiomeGenPlains;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.AnimalsConfig;
import com.marrybye.retromcrenewed.modules.animals.BeeFlowers;
import com.marrybye.retromcrenewed.modules.animals.block.BlockBeehive;
import com.marrybye.retromcrenewed.modules.animals.block.TileEntityBeehive;

/** BeehiveDecorator of 26.4: a nest below the crown of a tree, with its front to the south. */
public final class BeeNests {

    private static final float PLAINS = 0.05F;
    private static final float FLOWER_FOREST = 0.02F;
    private static final float FOREST = 0.002F;
    private static final float NEAR_FLOWERS = 0.05F;
    private static final int OAK = 0;
    private static final int BIRCH = 2;
    private static final int MAX_TRUNK = 20;
    private static final ForgeDirection[] SIDES = { ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST };

    private BeeNests() {}

    /** Trees stand in the chunks already, so their trunks are looked up in the part that is being populated. */
    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (!AnimalsConfig.generateBeeNests) return;
        int fromX = (chunkX << 4) + 8;
        int fromZ = (chunkZ << 4) + 8;
        for (int x = fromX; x < fromX + 16; x++) for (int z = fromZ; z < fromZ + 16; z++) {
            float chance = getChance(world.getBiomeGenForCoords(x, z));
            if (chance == 0) continue;
            int y = findTrunk(world, x, z);
            if (y >= 0 && random.nextFloat() < chance) place(world, random, x, y, z);
        }
    }

    private static float getChance(BiomeGenBase biome) {
        if (biome instanceof BiomeGenPlains) return PLAINS;
        if (biome == BiomeGenBase.getBiome(BiomeGenBase.forest.biomeID + 128)) return FLOWER_FOREST;
        return biome instanceof BiomeGenForest && biome != BiomeGenBase.roofedForest ? FOREST : 0;
    }

    private static boolean isTrunk(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        return block == Blocks.log && (meta == OAK || meta == BIRCH);
    }

    /** The lowest log of an oak or a birch, or -1. */
    public static int findTrunk(World world, int x, int z) {
        int y = world.getHeightValue(x, z);
        int left = MAX_TRUNK;
        while (left-- > 0 && y > 1 && !isTrunk(world, x, y, z)) {
            Block block = world.getBlock(x, y, z);
            if (block.isOpaqueCube() && block != Blocks.log) return -1;
            y--;
        }
        if (!isTrunk(world, x, y, z)) return -1;
        while (isTrunk(world, x, y - 1, z)) y--;
        return world.getBlock(x, y - 1, z) == Blocks.dirt ? y : -1;
    }

    private static void place(World world, Random random, int x, int base, int z) {
        int lowestLeaves = 0;
        for (int y = base; lowestLeaves == 0 && y < base + MAX_TRUNK; y++)
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                if (lowestLeaves == 0 && world.getBlock(x + dx, y, z + dz) == Blocks.leaves) lowestLeaves = y;
        int y = Math.max(lowestLeaves - 1, base + 1);
        if (isTrunk(world, x, y, z)) placeNest(world, random, x, y, z);
    }

    /** @param y the log that the nest hangs on */
    public static void placeNest(World world, Random random, int x, int y, int z) {
        if (!AnimalsConfig.generateBeeNests) return;
        List<ForgeDirection> sides = new ArrayList<>();
        Collections.addAll(sides, SIDES);
        Collections.shuffle(sides, random);
        for (ForgeDirection side : sides) {
            int nestX = x + side.offsetX;
            int nestZ = z + side.offsetZ;
            if (!world.isAirBlock(nestX, y, nestZ) || !world.isAirBlock(nestX, y, nestZ + 1)) continue;
            world.setBlock(nestX, y, nestZ, AnimalItems.beeNest, BlockBeehive.getMeta(ForgeDirection.SOUTH), 2);
            if (world.getTileEntity(nestX, y, nestZ) instanceof TileEntityBeehive nest)
                for (int bees = 2 + random.nextInt(2); bees > 0; bees--) nest.addNew(random.nextInt(599));
            return;
        }
    }

    /** After a sapling has grown: flowers around it can bring bees. */
    public static void onTreeGrown(World world, Random random, int x, int y, int z) {
        if (!AnimalsConfig.generateBeeNests || !isTrunk(world, x, y, z) || random.nextFloat() >= NEAR_FLOWERS) return;
        for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++)
            for (int dz = -2; dz <= 2; dz++) if (BeeFlowers.isFlower(world, x + dx, y + dy, z + dz)) {
                place(world, random, x, y, z);
                return;
            }
    }
}
