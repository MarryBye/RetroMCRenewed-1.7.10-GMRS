package com.marrybye.retromcrenewed.modules.pale;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.pale.block.BlockEyeblossom;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

final class PaleRecipes {

    private static final int CHARCOAL = 1;
    private static final int GRAY = 8;
    private static final int ORANGE = 14;

    private PaleRecipes() {}

    static void init() {
        ItemStack clump = new ItemStack(PaleBlocks.resinClump);
        ItemStack block = get("resin_block", 1);
        ItemStack bricks = get("resin_bricks", 1);
        GameRegistry.addRecipe(block, "###", "###", "###", '#', clump);
        GameRegistry.addShapelessRecipe(new ItemStack(PaleBlocks.resinClump, 9), block);
        GameRegistry.addSmelting(clump, new ItemStack(PaleBlocks.resinBrick), 0.1F);
        GameRegistry.addRecipe(bricks, "##", "##", '#', PaleBlocks.resinBrick);
        GameRegistry.addRecipe(get("chiseled_resin_bricks", 1), "#", "#", '#', get("resin_brick_slab", 1));
        CuttingRecipes.STONECUTTER.add(bricks, get("chiseled_resin_bricks", 1));
        GameRegistry.addRecipe(new ItemStack(PaleBlocks.carpet, 3), "##", '#', PaleBlocks.moss);
        GameRegistry
            .addRecipe(new ItemStack(PaleBlocks.creakingHeart), "L", "R", "L", 'L', get("pale_oak_log", 1), 'R', block);
        GameRegistry.addShapelessRecipe(
            new ItemStack(Items.dye, 1, GRAY),
            new ItemStack(PaleBlocks.eyeblossom, 1, BlockEyeblossom.CLOSED));
        GameRegistry.addShapelessRecipe(
            new ItemStack(Items.dye, 1, ORANGE),
            new ItemStack(PaleBlocks.eyeblossom, 1, BlockEyeblossom.OPEN));
        for (String name : new String[] { "pale_oak_log", "pale_oak_wood", "stripped_pale_oak_log",
            "stripped_pale_oak_wood" })
            GameRegistry.addSmelting(get(name, 1), new ItemStack(Items.coal, 1, CHARCOAL), 0.15F);
        GameRegistry.addSmelting(PaleBlocks.leaves, new ItemStack(NatureBlocks.leafLitter), 0.1F);
        OreDictionary.registerOre("treeSapling", PaleBlocks.sapling);
        OreDictionary.registerOre("treeLeaves", PaleBlocks.leaves);
        compost(0.3F, PaleBlocks.leaves, PaleBlocks.sapling, PaleBlocks.carpet, PaleBlocks.hangingMoss);
        compost(0.65F, PaleBlocks.moss, PaleBlocks.eyeblossom);
    }

    private static void compost(float chance, Block... plants) {
        for (Block plant : plants) BlockComposter.addCompost(Item.getItemFromBlock(plant), chance);
    }

    private static ItemStack get(String name, int count) {
        return ModernBlocks.getStack(name, count);
    }
}
