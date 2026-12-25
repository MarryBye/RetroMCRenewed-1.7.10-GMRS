package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.workstations.recipe.StonecutterRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

/** The recipes of 26.4 for the content of this module. */
final class EndRecipes {

    private EndRecipes() {}

    static void init() {
        ItemStack endStone = new ItemStack(Blocks.end_stone);
        add("end_stone_bricks", 4, "##", "##", '#', endStone);
        StonecutterRecipes.add(endStone, get("end_stone_bricks"));
        BuildingParts.cut(endStone, "end_stone_brick");

        GameRegistry.addSmelting(EndBlocks.chorusFruit, new ItemStack(EndBlocks.poppedChorusFruit), 0.1F);
        add("purpur_block", 4, "##", "##", '#', EndBlocks.poppedChorusFruit);
        add("purpur_pillar", 1, "#", "#", '#', get("purpur_slab"));
        add("purpur_stairs", 4, "#  ", "## ", "###", '#', EndBlocks.purpurBlock);
        add("purpur_slab", 6, "###", '#', EndBlocks.purpurBlock);
        StonecutterRecipes.add(get("purpur_block"), get("purpur_pillar"));
        BuildingParts.cut(get("purpur_block"), "purpur");
        GameRegistry.addShapedRecipe(
            new ItemStack(EndBlocks.endCrystal),
            "GGG",
            "GEG",
            "GTG",
            'G',
            Blocks.glass,
            'E',
            Items.ender_eye,
            'T',
            Items.ghast_tear);
        add("end_rod", 4, "/", "#", '/', Items.blaze_rod, '#', EndBlocks.poppedChorusFruit);
    }

    private static void add(String name, int count, Object... recipe) {
        GameRegistry.addShapedRecipe(ModernBlocks.getStack(name, count), recipe);
    }

    private static ItemStack get(String name) {
        return ModernBlocks.getStack(name, 1);
    }
}
