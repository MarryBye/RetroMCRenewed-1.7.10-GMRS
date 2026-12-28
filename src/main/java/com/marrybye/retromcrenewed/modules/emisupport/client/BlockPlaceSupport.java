package com.marrybye.retromcrenewed.modules.emisupport.client;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.BlockPlace;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.BlockPlaceEmiRecipe;

/** Where flowers, trees, stones and all other blocks of the world are. */
final class BlockPlaceSupport {

    private BlockPlaceSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("block_places", new ItemStack(Blocks.grass));
        registry.addCategory(category);
        for (BlockPlace place : BlockPlace.getAll()) {
            registry.addRecipe(new BlockPlaceEmiRecipe(category, Emi.id("place", place.block), place));
        }
    }
}
