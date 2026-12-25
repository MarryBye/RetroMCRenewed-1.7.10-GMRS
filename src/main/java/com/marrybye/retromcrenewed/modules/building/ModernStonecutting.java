package com.marrybye.retromcrenewed.modules.building;

import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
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
        ItemStack red = ModernBlocks.getStack("red_sandstone", 1);
        for (String name : new String[] { "chiseled_red_sandstone", "cut_red_sandstone" }) {
            StonecutterRecipes.add(red, ModernBlocks.getStack(name, 1));
        }
        for (ItemStack input : new ItemStack[] { red, ModernBlocks.getStack("cut_red_sandstone", 1) }) {
            StonecutterRecipes.add(input, ModernBlocks.getStack("cut_red_sandstone_slab", 2));
        }
        for (int meta : new int[] { 0, ModernBlocks.CUT }) {
            StonecutterRecipes
                .add(new ItemStack(Blocks.sandstone, 1, meta), ModernBlocks.getStack("cut_sandstone_slab", 2));
        }
        BuildingParts.cut(ModernBlocks.getStack("smooth_red_sandstone", 1), "smooth_red_sandstone");
        StonecutterRecipes.add(new ItemStack(OceanBlocks.prismarine), ModernBlocks.getStack("prismarine_wall", 1));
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
