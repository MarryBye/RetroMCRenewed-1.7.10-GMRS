package com.marrybye.retromcrenewed.modules.emisupport.client;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.MultiblockEmiRecipe;

/** Everything that is built out of several blocks. */
final class MultiblockSupport {

    private MultiblockSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("multiblocks", new ItemStack(Blocks.brick_block));
        registry.addCategory(category);
        for (Multiblock structure : Multiblocks.getAll())
            registry.addRecipe(new MultiblockEmiRecipe(category, Emi.id("multiblock", structure.getId()), structure));
    }
}
