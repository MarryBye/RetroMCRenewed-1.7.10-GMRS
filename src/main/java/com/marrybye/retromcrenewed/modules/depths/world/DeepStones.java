package com.marrybye.retromcrenewed.modules.depths.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenHills;
import net.minecraft.world.gen.feature.WorldGenMinable;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernBlocks.Variant;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.depths.DepthsBlocks;
import com.marrybye.retromcrenewed.modules.depths.DepthsConfig;
import com.marrybye.retromcrenewed.modules.depths.block.BlockDeepslate;

/**
 * The features {@code ore_granite}, {@code ore_diorite}, {@code ore_andesite} and {@code ore_tuff} of 26.4. A height
 * that
 * 1.7.10 lacks, or that is deepslate here, gives no blob: so there are as many of them in the same amount of stone.
 */
public final class DeepStones {

    private static final String[] STONES = { "granite", "diorite", "andesite" };
    private static final int SIZE = 64;
    private static final int COUNT = 2;
    private static final int LOWER_TOP = 60;
    private static final int UPPER_RARITY = 6;
    private static final int UPPER_BOTTOM = 64;
    private static final int UPPER_TOP = 128;
    /** From the bottom of 26.4 to the end of its deepslate. */
    private static final int TUFF_DEPTH = 64;
    /** A blob reaches 11 blocks from its middle and has to stay in the chunks of its turn. */
    private static final int MARGIN = 3;

    private DeepStones() {}

    /** What {@link #generate} does, for those who show it. */
    public static List<OreDeposit> getDeposits() {
        List<OreDeposit> deposits = new ArrayList<>();
        if (!DepthsConfig.generateStones) return deposits;
        int bottom = DepthsConfig.generateDeepslate ? DepthsConfig.deepslateHeight : 0;
        for (String name : STONES) {
            Variant stone = ModernBlocks.find(name);
            ItemStack stack = new ItemStack(stone.block, 1, stone.meta);
            deposits.add(
                OreDeposit.of(stack, bottom, LOWER_TOP)
                    .veins((double) COUNT * (LOWER_TOP - bottom + 1) / (LOWER_TOP + 1), SIZE));
            deposits.add(
                OreDeposit.of(stack, UPPER_BOTTOM, UPPER_TOP)
                    .veins(1.0D / UPPER_RARITY, SIZE));
        }
        if (bottom > 0) deposits.add(
            OreDeposit.of(CaveBlocks.tuff, 1, bottom)
                .veins((double) COUNT * bottom / (TUFF_DEPTH + 1), SIZE));
        return deposits;
    }

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (DepthsConfig.generateDeepslate) infest(world, chunkX * 16 + 8, chunkZ * 16 + 8);
        if (!DepthsConfig.generateStones) return;
        int bottom = DepthsConfig.generateDeepslate ? DepthsConfig.deepslateHeight : 0;
        for (String stone : STONES) {
            Variant variant = ModernBlocks.find(stone);
            if (random.nextInt(UPPER_RARITY) == 0) {
                int y = UPPER_BOTTOM + random.nextInt(UPPER_TOP - UPPER_BOTTOM + 1);
                blob(world, random, chunkX, y, chunkZ, variant.block, variant.meta);
            }
            for (int i = 0; i < COUNT; i++) {
                int y = random.nextInt(LOWER_TOP + 1);
                if (y >= bottom) blob(world, random, chunkX, y, chunkZ, variant.block, variant.meta);
            }
        }
        for (int i = 0; i < COUNT; i++) {
            int y = bottom - random.nextInt(TUFF_DEPTH + 1);
            if (y > 0) blob(world, random, chunkX, y, chunkZ, CaveBlocks.tuff, 0);
        }
    }

    private static void blob(World world, Random random, int chunkX, int y, int chunkZ, Block block, int meta) {
        int range = 16 - 2 * MARGIN;
        new WorldGenMinable(block, meta, SIZE, Blocks.stone).generate(
            world,
            random,
            chunkX * 16 + MARGIN + random.nextInt(range),
            y,
            chunkZ * 16 + MARGIN + random.nextInt(range));
    }

    /** The hills of 1.7.10 have put infested stone into the deepslate. */
    private static void infest(World world, int startX, int startZ) {
        if (!(world.getBiomeGenForCoords(startX + 8, startZ + 8) instanceof BiomeGenHills)) return;
        int top = DepthsConfig.deepslateHeight + DeepslateLayer.GRADIENT;
        for (int x = startX; x < startX + 16; x++) for (int z = startZ; z < startZ + 16; z++) {
            for (int y = 1; y < top; y++) {
                if (world.getBlock(x, y, z) == Blocks.monster_egg && world.getBlockMetadata(x, y, z) == 0
                    && DeepslateLayer.isDeep(world, x, y, z))
                    world.setBlock(x, y, z, DepthsBlocks.deepslate, BlockDeepslate.INFESTED, 2);
            }
        }
    }
}
