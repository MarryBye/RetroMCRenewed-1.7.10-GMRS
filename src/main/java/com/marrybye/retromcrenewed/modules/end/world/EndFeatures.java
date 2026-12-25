package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import com.marrybye.retromcrenewed.modules.end.block.BlockChorusFlower;
import com.marrybye.retromcrenewed.modules.end.dragon.DragonFight;
import com.marrybye.retromcrenewed.modules.end.dragon.EndSpikes;

import cpw.mods.fml.common.IWorldGenerator;

/** What the biomes of 26.4 place on the outer islands, with the counts of their files. */
public class EndFeatures implements IWorldGenerator {

    private static final int ISLAND_CHANCE = 14;
    private static final int GATEWAY_CHANCE = 700;
    private static final int CHORUS_SPREAD = 8;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (DragonFight.get(world) != null) EndSpikes.generate(world, chunkX, chunkZ);
        if (!(world.getWorldChunkManager() instanceof EndBiomeSource)) return;
        int startX = chunkX * 16 + 8;
        int startZ = chunkZ * 16 + 8;
        if (random.nextInt(ISLAND_CHANCE) == 0) {
            int count = random.nextInt(4) == 0 ? 2 : 1;
            for (int i = 0; i < count; i++) {
                int x = startX + random.nextInt(16);
                int z = startZ + random.nextInt(16);
                int y = 55 + random.nextInt(16);
                if (isIn(world, x, z, EndBiomes.smallIslands)) placeIsland(world, random, x, y, z);
            }
        }
        if (random.nextInt(GATEWAY_CHANCE) == 0) {
            int x = startX + 1 + random.nextInt(14);
            int z = startZ + 1 + random.nextInt(14);
            if (isIn(world, x, z, EndBiomes.highlands)) {
                int y = world.getHeightValue(x, z) + 3 + random.nextInt(7);
                EndGateways.place(world, x, y, z, world.provider.getEntrancePortalLocation(), true);
            }
        }
        for (int i = random.nextInt(5); i > 0; i--) {
            int x = startX + random.nextInt(16);
            int z = startZ + random.nextInt(16);
            int y = world.getHeightValue(x, z);
            if (isIn(world, x, z, EndBiomes.highlands) && world.isAirBlock(x, y, z)
                && world.getBlock(x, y - 1, z) == Blocks.end_stone) {
                BlockChorusFlower.generatePlant(world, x, y, z, random, CHORUS_SPREAD);
            }
        }
    }

    private static boolean isIn(World world, int x, int z, BiomeGenBase biome) {
        return world.getBiomeGenForCoords(x, z) == biome;
    }

    /** EndIslandFeature. */
    static void placeIsland(World world, Random random, int x, int y, int z) {
        float size = random.nextInt(3) + 4;
        for (int down = 0; size > 0.5F; down++) {
            int from = MathHelper.floor_float(-size);
            int to = MathHelper.ceiling_float_int(size);
            for (int atX = from; atX <= to; atX++) {
                for (int atZ = from; atZ <= to; atZ++) {
                    if (atX * atX + atZ * atZ <= (size + 1) * (size + 1))
                        world.setBlock(x + atX, y - down, z + atZ, Blocks.end_stone, 0, 2);
                }
            }
            size -= random.nextInt(2) + 0.5F;
        }
    }
}
