package com.marrybye.retromcrenewed.modules.animals;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;

import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

/** The tags bee_attractive and bee_food. */
public final class BeeFlowers {

    private static final int UPPER_HALF = 8;
    /** Tall grass and fern are double plants without a flower. */
    private static final int TALL_GRASS = 2;
    private static final int LARGE_FERN = 3;
    private static final int FLOWERING = 1;
    private static final int ALL = 0xFFFF;
    /** With a bit for each metadata that is a flower. */
    private static final Map<Block, Integer> MORE = new HashMap<>();

    private BeeFlowers() {}

    /** For the flowers of other modules. */
    public static void add(Block flower) {
        add(flower, ALL);
    }

    /** @param metas a bit for each metadata that attracts bees */
    public static void add(Block flower, int metas) {
        MORE.put(flower, metas);
    }

    static void init() {
        add(CaveBlocks.sporeBlossom);
        add(WetlandBlocks.mangrovePropagule);
    }

    public static boolean isFlower(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (block instanceof BlockDoublePlant) {
            boolean upper = (meta & UPPER_HALF) != 0;
            int kind = (upper ? world.getBlockMetadata(x, y - 1, z) : meta) & 7;
            return kind == 0 ? upper : kind != TALL_GRASS && kind != LARGE_FERN;
        }
        return isFlower(block, meta);
    }

    private static boolean isFlower(Block block, int meta) {
        if (block instanceof BlockFlower || (MORE.getOrDefault(block, 0) >> meta & 1) != 0) return true;
        return (block == CaveBlocks.azalea || block == CaveBlocks.azaleaLeaves) && (meta & FLOWERING) != 0;
    }

    public static boolean isFood(ItemStack stack) {
        if (stack == null) return false;
        Block block = Block.getBlockFromItem(stack.getItem());
        int meta = stack.getItemDamage();
        if (block == Blocks.double_plant) return meta != TALL_GRASS && meta != LARGE_FERN;
        return isFlower(block, meta);
    }
}
