package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.workstations.recipe.StonecutterRecipes;

/** Recipes of the stonecutter for the blocks of this module. */
final class ModernStonecutting {

    private ModernStonecutting() {}

    static void register() {
        for (String stone : new String[] { "granite", "diorite", "andesite" }) {
            String polished = "polished_" + stone;
            ItemStack base = ModernBlocks.getStack(stone, 1);
            StonecutterRecipes.add(base, ModernBlocks.getStack(stone + "_slab", 2));
            StonecutterRecipes.add(base, ModernBlocks.getStack(stone + "_stairs", 1));
            StonecutterRecipes.add(base, ModernBlocks.getStack(stone + "_wall", 1));
            StonecutterRecipes.add(base, ModernBlocks.getStack(polished, 1));
            for (ItemStack input : new ItemStack[] { base, ModernBlocks.getStack(polished, 1) }) {
                StonecutterRecipes.add(input, ModernBlocks.getStack(polished + "_slab", 2));
                StonecutterRecipes.add(input, ModernBlocks.getStack(polished + "_stairs", 1));
            }
        }
        StonecutterRecipes.add(new ItemStack(Blocks.sandstone), ModernBlocks.getStack("sandstone_wall", 1));
        ItemStack smoothSandstone = ModernBlocks.getStack("smooth_sandstone", 1);
        StonecutterRecipes.add(smoothSandstone, ModernBlocks.getStack("smooth_sandstone_slab", 2));
        StonecutterRecipes.add(smoothSandstone, ModernBlocks.getStack("smooth_sandstone_stairs", 1));
        StonecutterRecipes.add(ModernBlocks.getStack("smooth_stone", 1), new ItemStack(Blocks.stone_slab, 2, 0));
        ItemStack mossy = new ItemStack(Blocks.mossy_cobblestone);
        StonecutterRecipes.add(mossy, ModernBlocks.getStack("mossy_cobblestone_slab", 2));
        StonecutterRecipes.add(mossy, ModernBlocks.getStack("mossy_cobblestone_stairs", 1));
        StonecutterRecipes.add(mossy, new ItemStack(Blocks.cobblestone_wall, 1, 1));
    }
}
