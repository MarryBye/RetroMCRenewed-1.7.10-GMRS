package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.recipe.CuttingRecipes;

/** Recipes of the stonecutter for the blocks of this module. */
final class ModernStonecutting {

    private ModernStonecutting() {}

    static void register() {
        for (String stone : new String[] { "granite", "diorite", "andesite" }) {
            String polished = "polished_" + stone;
            ItemStack base = ModernBlocks.getStack(stone, 1);
            CuttingRecipes.STONECUTTER.add(base, ModernBlocks.getStack(stone + "_slab", 2));
            CuttingRecipes.STONECUTTER.add(base, ModernBlocks.getStack(stone + "_stairs", 1));
            CuttingRecipes.STONECUTTER.add(base, ModernBlocks.getStack(stone + "_wall", 1));
            CuttingRecipes.STONECUTTER.add(base, ModernBlocks.getStack(polished, 1));
            for (ItemStack input : new ItemStack[] { base, ModernBlocks.getStack(polished, 1) }) {
                CuttingRecipes.STONECUTTER.add(input, ModernBlocks.getStack(polished + "_slab", 2));
                CuttingRecipes.STONECUTTER.add(input, ModernBlocks.getStack(polished + "_stairs", 1));
            }
        }
        CuttingRecipes.STONECUTTER.add(new ItemStack(Blocks.sandstone), ModernBlocks.getStack("sandstone_wall", 1));
        ItemStack red = ModernBlocks.getStack("red_sandstone", 1);
        for (String name : new String[] { "chiseled_red_sandstone", "cut_red_sandstone" }) {
            CuttingRecipes.STONECUTTER.add(red, ModernBlocks.getStack(name, 1));
        }
        for (ItemStack input : new ItemStack[] { red, ModernBlocks.getStack("cut_red_sandstone", 1) }) {
            CuttingRecipes.STONECUTTER.add(input, ModernBlocks.getStack("cut_red_sandstone_slab", 2));
        }
        for (int meta : new int[] { 0, BuildingBlocks.CUT }) {
            CuttingRecipes.STONECUTTER
                .add(new ItemStack(Blocks.sandstone, 1, meta), ModernBlocks.getStack("cut_sandstone_slab", 2));
        }
        BuildingParts.cut(ModernBlocks.getStack("smooth_red_sandstone", 1), "smooth_red_sandstone");
        CuttingRecipes.STONECUTTER.add(ModernItems.find("prismarine", 1), ModernBlocks.getStack("prismarine_wall", 1));
        ItemStack smoothSandstone = ModernBlocks.getStack("smooth_sandstone", 1);
        CuttingRecipes.STONECUTTER.add(smoothSandstone, ModernBlocks.getStack("smooth_sandstone_slab", 2));
        CuttingRecipes.STONECUTTER.add(smoothSandstone, ModernBlocks.getStack("smooth_sandstone_stairs", 1));
        CuttingRecipes.STONECUTTER
            .add(ModernBlocks.getStack("smooth_stone", 1), new ItemStack(Blocks.stone_slab, 2, 0));
        ItemStack mossy = new ItemStack(Blocks.mossy_cobblestone);
        CuttingRecipes.STONECUTTER.add(mossy, ModernBlocks.getStack("mossy_cobblestone_slab", 2));
        CuttingRecipes.STONECUTTER.add(mossy, ModernBlocks.getStack("mossy_cobblestone_stairs", 1));
        CuttingRecipes.STONECUTTER.add(mossy, new ItemStack(Blocks.cobblestone_wall, 1, 1));
    }
}
