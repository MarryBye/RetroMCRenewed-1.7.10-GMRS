package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenJungle;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenShrub;

public class BiomeGenBambooJungle extends BiomeGenJungle {

    BiomeGenBambooJungle(int id) {
        super(id, false);
        this.setBiomeName("Bamboo Jungle");
        this.setColor(0x768E14);
        this.func_76733_a(0x537B09);
        this.setTemperatureRainfall(0.95F, 0.9F);
        this.theBiomeDecorator.treesPerChunk = 30;
    }

    /** Borders with other jungles are no jungle edges. */
    @Override
    public Class<? extends BiomeGenBase> getBiomeClass() {
        return BiomeGenJungle.class;
    }

    /** The feature bamboo_vegetation. */
    @Override
    public WorldGenAbstractTree func_150567_a(Random random) {
        if (random.nextFloat() < 0.05F) return this.worldGeneratorBigTree;
        if (random.nextFloat() < 0.15F) return new WorldGenShrub(3, 0);
        return random.nextFloat() < 0.7F ? new WorldGenMegaJungle(false, 10, 20, 3, 3) : new Grass();
    }

    private static final class Grass extends WorldGenAbstractTree {

        private static final int TRIES = 32;
        private static final int GRASS = 1;
        private static final int FERN = 2;

        Grass() {
            super(false);
        }

        @Override
        public boolean generate(World world, Random random, int x, int y, int z) {
            for (int i = 0; i < TRIES; i++) {
                int grassX = x + NaturePlants.spread(random, 7);
                int grassY = y + NaturePlants.spread(random, 3);
                int grassZ = z + NaturePlants.spread(random, 7);
                if (world.isAirBlock(grassX, grassY, grassZ)
                    && world.getBlock(grassX, grassY - 1, grassZ) == Blocks.grass)
                    world.setBlock(grassX, grassY, grassZ, Blocks.tallgrass, random.nextInt(4) == 0 ? FERN : GRASS, 2);
            }
            return true;
        }
    }
}
