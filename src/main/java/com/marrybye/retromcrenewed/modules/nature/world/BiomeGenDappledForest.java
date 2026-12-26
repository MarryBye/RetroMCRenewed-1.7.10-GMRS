package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenTaiga2;

import com.marrybye.retromcrenewed.common.world.NormalNoise;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;
import com.marrybye.retromcrenewed.modules.nature.block.BlockPoplarLeaves;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The dappled forest of 26.4. The foxes of it and the colour of its fog are missing, because 1.7.10 has neither foxes
 * nor fogs of biomes.
 */
public class BiomeGenDappledForest extends BiomeGenBase {

    private static final int GRASS = 0xDF6827;
    private static final int FOLIAGE = 0xE68E30;
    private static final int SKY = 0x7CA3FF;
    private static final int COARSE = 1;
    private static final double COARSE_FROM = 1.2D;
    /** Weights of trees_dappled_forest. */
    private static final int RED = 200;
    private static final int ORANGE = 240;
    private static final int YELLOW = 90;
    private static final int SPRUCE = 27;
    private static final int FALLEN = 120;

    private NormalNoise patches;
    private long patchesSeed;

    BiomeGenDappledForest(int id) {
        super(id);
        this.setBiomeName("Dappled Forest");
        this.setColor(GRASS);
        this.setTemperatureRainfall(0.6F, 0.6F);
        this.setHeight(height_Default);
        // The colour of water comes from BiomeWaterFogColors.
        this.waterColorMultiplier = 0xFFFFFF;
        this.spawnableCreatureList.clear();
        this.addAnimal(EntitySheep.class, 12, 4, 4);
        this.addAnimal(EntityPig.class, 10, 4, 4);
        this.addAnimal(EntityChicken.class, 10, 4, 4);
        this.addAnimal(EntityCow.class, 8, 4, 4);
        this.addAnimal(EntityRabbit.class, 4, 2, 4);
        this.theBiomeDecorator.treesPerChunk = 6;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 2;
    }

    @SuppressWarnings("unchecked")
    private void addAnimal(Class<? extends EntityLiving> type, int weight, int min, int max) {
        this.spawnableCreatureList.add(new SpawnListEntry(type, weight, min, max));
    }

    @Override
    public WorldGenAbstractTree func_150567_a(Random random) {
        int choice = random.nextInt(RED + ORANGE + YELLOW + SPRUCE + FALLEN);
        if (choice < RED) return new PoplarTree(false, BlockPoplarLeaves.RED, true);
        choice -= RED;
        if (choice < ORANGE) return new PoplarTree(false, BlockPoplarLeaves.ORANGE, true);
        choice -= ORANGE;
        if (choice < YELLOW) return new PoplarTree(false, BlockPoplarLeaves.YELLOW, true);
        return choice - YELLOW < SPRUCE ? new WorldGenTaiga2(false) : new FallenPoplar();
    }

    /** overworld/biome_surface/dappled_forest: spots of coarse dirt. */
    @Override
    public void genTerrainBlocks(World world, Random random, Block[] blocks, byte[] metas, int x, int z, double noise) {
        if (this.patches == null || this.patchesSeed != world.getSeed()) {
            this.patchesSeed = world.getSeed();
            this.patches = new NormalNoise(this.patchesSeed, "small_patch", -3, 0.955388882960065D, 3);
        }
        boolean coarse = this.patches.get(x, 0, z) >= COARSE_FROM;
        this.topBlock = coarse ? Blocks.dirt : Blocks.grass;
        this.field_150604_aj = coarse ? COARSE : 0;
        super.genTerrainBlocks(world, random, blocks, metas, x, z, noise);
        this.topBlock = Blocks.grass;
        this.field_150604_aj = 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return GRASS;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return FOLIAGE;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getSkyColorByTemp(float temperature) {
        return SKY;
    }
}
