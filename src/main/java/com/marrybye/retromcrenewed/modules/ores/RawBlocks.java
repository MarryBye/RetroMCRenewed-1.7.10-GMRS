package com.marrybye.retromcrenewed.modules.ores;

import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.modules.ores.ore.Ore;

import cpw.mods.fml.common.registry.GameRegistry;

/** Blocks of nine raw ores, for those that 26.4 has. */
final class RawBlocks {

    private static final String[] ORES = { "Iron", "Copper", "Gold" };
    private static final int[] LEVELS = { 1, 1, 2 };
    private static final ItemStack[] BLOCKS = new ItemStack[ORES.length];

    private RawBlocks() {}

    static void init() {
        for (int i = 0; i < ORES.length; i++) {
            BLOCKS[i] = BlockCubes
                .add("raw_" + ORES[i].toLowerCase(Locale.ROOT) + "_block", 5, 6, Block.soundTypePiston);
            Block.getBlockFromItem(BLOCKS[i].getItem())
                .setHarvestLevel("pickaxe", LEVELS[i], BLOCKS[i].getItemDamage());
        }
    }

    static void addRecipes() {
        for (int i = 0; i < ORES.length; i++) {
            Ore ore = Ores.getOre(ORES[i]);
            if (ore == null || Ores.itemChunk == null || !ore.isActive() || !ore.rawOre()) continue;
            ItemStack chunk = new ItemStack(Ores.itemChunk, 1, ore.meta);
            GameRegistry.addShapedRecipe(BLOCKS[i].copy(), "###", "###", "###", '#', chunk);
            GameRegistry.addShapelessRecipe(new ItemStack(Ores.itemChunk, 9, ore.meta), BLOCKS[i].copy());
        }
    }
}
