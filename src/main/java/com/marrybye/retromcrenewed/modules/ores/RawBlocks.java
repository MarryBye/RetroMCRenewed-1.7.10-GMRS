package com.marrybye.retromcrenewed.modules.ores;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.modules.ores.ore.BlockRawOre;
import com.marrybye.retromcrenewed.modules.ores.ore.ItemBlockRawOre;
import com.marrybye.retromcrenewed.modules.ores.ore.Ore;

import cpw.mods.fml.common.registry.GameRegistry;

/** Blocks of nine raw ores: those of 26.4 for iron, copper and gold, and ones made in the same way for all others. */
final class RawBlocks {

    private static final String[] ORES = { "Iron", "Copper", "Gold" };
    private static final int[] LEVELS = { 1, 1, 2 };
    private static final ItemStack[] BLOCKS = new ItemStack[ORES.length];
    /** Only those with an ore that exists; sixteen ores share an id. */
    private static final Map<Integer, Block> PAGES = new HashMap<>();

    private RawBlocks() {}

    static void init() {
        for (int i = 0; i < ORES.length; i++) {
            BLOCKS[i] = BlockCubes
                .add("raw_" + ORES[i].toLowerCase(Locale.ROOT) + "_block", 5, 6, Block.soundTypePiston);
            Block.getBlockFromItem(BLOCKS[i].getItem())
                .setHarvestLevel("pickaxe", LEVELS[i], BLOCKS[i].getItemDamage());
        }
    }

    /** Once it is known which materials the pack has; again for those that came late. */
    static void register() {
        for (Ore ore : Ores.oreStorage) {
            if (!ore.enableRawBlock || !ore.isActive() || ore.rawBlock() != null) continue;
            ore.setRawBlock(find(ore));
            for (String name : ore.oreNames) {
                String material = Ores.oreMaterial(name);
                if (material != null) OreDictionary.registerOre("blockRaw" + material, ore.rawBlock());
            }
        }
    }

    private static ItemStack find(Ore ore) {
        for (int i = 0; i < ORES.length; i++) if (ORES[i].equals(ore.name)) return BLOCKS[i];
        int page = ore.meta / BlockRawOre.PER_BLOCK;
        Block block = PAGES.computeIfAbsent(
            page,
            number -> GameRegistry
                .registerBlock(new BlockRawOre(number), ItemBlockRawOre.class, "raw_ores_" + (number + 1)));
        return new ItemStack(block, 1, ore.meta % BlockRawOre.PER_BLOCK);
    }

    static void addRecipes() {
        for (Ore ore : Ores.oreStorage) {
            if (ore.rawBlock() == null) continue;
            ItemStack content = getContent(ore);
            if (!isOnlyFound(ore)) GameRegistry.addShapedRecipe(ore.rawBlock(), "###", "###", "###", '#', content);
            ItemStack nine = content.copy();
            nine.stackSize = 9;
            GameRegistry.addShapelessRecipe(nine, ore.rawBlock());
        }
    }

    /** Nine gems are the block of the gem already, so their raw block is not crafted. */
    private static boolean isOnlyFound(Ore ore) {
        return getContent(ore) == ore.finishedDrop;
    }

    /** What the block of the ore drops. */
    private static ItemStack getContent(Ore ore) {
        if (ore.swapsDrops()) return new ItemStack(Ores.itemChunk, 1, ore.meta);
        if (ore.finishedDrop != null) return ore.finishedDrop;
        return ore.blockStack(0);
    }
}
