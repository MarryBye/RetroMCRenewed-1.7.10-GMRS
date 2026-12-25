package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.Random;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The cherry grove. 26.4 puts it on the slopes of mountains; without slopes in 1.7.10 it is a high hilly land. */
public class BiomeGenCherryGrove extends BiomeGenBase {

    private static final int GREEN = 0xB6DB61;

    BiomeGenCherryGrove(int id) {
        super(id);
        this.setBiomeName("Cherry Grove");
        this.setColor(0xFFB6D9);
        this.setTemperatureRainfall(0.5F, 0.8F);
        this.setHeight(new Height(1, 0.3F));
        // The colour of water comes from BiomeWaterFogColors.
        this.waterColorMultiplier = 0xFFFFFF;
        this.spawnableCreatureList.clear();
        this.addAnimal(EntityPig.class, 1, 1, 2);
        this.addAnimal(EntityRabbit.class, 2, 2, 6);
        this.addAnimal(EntitySheep.class, 2, 2, 4);
        this.theBiomeDecorator.treesPerChunk = 10;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 5;
    }

    @SuppressWarnings("unchecked")
    /** The noise of the flowers of all biomes, which only biomes may see. */
    static double getPlantNoise(double x, double z) {
        return plantNoise.func_151601_a(x, z);
    }

    private void addAnimal(Class<? extends EntityLiving> type, int weight, int min, int max) {
        this.spawnableCreatureList.add(new SpawnListEntry(type, weight, min, max));
    }

    @Override
    public WorldGenAbstractTree func_150567_a(Random random) {
        return new CherryTree(false, true);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return GREEN;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return GREEN;
    }
}
