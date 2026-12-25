package com.marrybye.retromcrenewed.modules.depths;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

final class DepthsRecipes {

    private DepthsRecipes() {}

    static void init() {
        ItemStack deepslate = new ItemStack(DepthsBlocks.deepslate);
        ItemStack tuff = new ItemStack(CaveBlocks.tuff);
        ItemStack calcite = new ItemStack(CaveBlocks.calcite);

        square(get("cobbled_deepslate"), "polished_deepslate");
        square(get("polished_deepslate"), "deepslate_bricks");
        square(get("deepslate_bricks"), "deepslate_tiles");
        square(tuff, "polished_tuff");
        square(get("polished_tuff"), "tuff_bricks");
        square(calcite, "polished_calcite");
        square(get("polished_calcite"), "polished_calcite_bricks");
        column(get("cobbled_deepslate_slab"), "chiseled_deepslate", 1);
        column(get("tuff_slab"), "chiseled_tuff", 1);
        column(get("tuff_brick_slab"), "chiseled_tuff_bricks", 1);
        column(calcite, "calcite_pillar", 2);
        smelt("cobbled_deepslate", "deepslate");
        smelt("deepslate_bricks", "cracked_deepslate_bricks");
        smelt("deepslate_tiles", "cracked_deepslate_tiles");
        BuildingParts.addStoneTools(get("cobbled_deepslate"));

        cutDown(deepslate, "cobbled_deepslate", "polished_deepslate", "deepslate_bricks", "deepslate_tiles");
        cutDown(tuff, "polished_tuff", "tuff_bricks");
        cutDown(calcite, "polished_calcite", "polished_calcite_bricks");
        cut(deepslate, "chiseled_deepslate");
        cut(get("cobbled_deepslate"), "chiseled_deepslate");
        cut(tuff, "chiseled_tuff");
        for (ItemStack input : new ItemStack[] { tuff, get("polished_tuff"), get("tuff_bricks") })
            cut(input, "chiseled_tuff_bricks");
        cut(calcite, "calcite_pillar");
    }

    /** Every stone gives the ones after it and their shapes. */
    private static void cutDown(ItemStack raw, String... stones) {
        for (int from = -1; from < stones.length - 1; from++) {
            ItemStack input = from < 0 ? raw : get(stones[from]);
            for (int to = from + 1; to < stones.length; to++) {
                cut(input, stones[to]);
                BuildingParts.cut(input, stones[to].replaceAll("(brick|tile)s$", "$1"));
            }
        }
    }

    private static void cut(ItemStack input, String result) {
        CuttingRecipes.STONECUTTER.add(input, get(result));
    }

    private static void square(ItemStack from, String to) {
        GameRegistry.addRecipe(ModernBlocks.getStack(to, 4), "##", "##", '#', from);
    }

    private static void column(ItemStack from, String to, int count) {
        GameRegistry.addRecipe(ModernBlocks.getStack(to, count), "#", "#", '#', from);
    }

    private static void smelt(String from, String to) {
        GameRegistry.addSmelting(get(from), get(to), 0.1F);
    }

    private static ItemStack get(String name) {
        return ModernBlocks.getStack(name, 1);
    }
}
