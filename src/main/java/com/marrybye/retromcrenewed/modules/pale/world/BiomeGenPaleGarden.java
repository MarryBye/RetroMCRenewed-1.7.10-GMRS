package com.marrybye.retromcrenewed.modules.pale.world;

import java.util.Random;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.block.BlockEyeblossom;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The pale garden of 26.4. No animals live there. */
public class BiomeGenPaleGarden extends BiomeGenBase {

    private static final int GRASS = 0x778272;
    private static final int FOLIAGE = 0x878D76;
    private static final int SKY = 0xB9B9B9;
    /** One tree of ten has a creaking heart. */
    private static final int HEART_CHANCE = 10;

    BiomeGenPaleGarden(int id) {
        super(id);
        this.setBiomeName("Pale Garden");
        this.setColor(GRASS);
        this.setTemperatureRainfall(0.7F, 0.8F);
        this.setHeight(height_Default);
        // The colour of water comes from BiomeWaterFogColors.
        this.waterColorMultiplier = 0xFFFFFF;
        this.spawnableCreatureList.clear();
        this.theBiomeDecorator.treesPerChunk = 16;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 2;
        this.flowers.clear();
        this.addFlower(PaleBlocks.eyeblossom, BlockEyeblossom.CLOSED, 10);
    }

    @Override
    public WorldGenAbstractTree func_150567_a(Random random) {
        return PaleOakTree.natural(random.nextInt(HEART_CHANCE) == 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeGrassColor(int x, int y, int z) {
        return GRASS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeFoliageColor(int x, int y, int z) {
        return FOLIAGE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSkyColorByTemp(float temperature) {
        return SKY;
    }
}
