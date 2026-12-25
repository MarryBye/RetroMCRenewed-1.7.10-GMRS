package com.marrybye.retromcrenewed.modules.copper;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

final class CopperRecipes {

    private static final String INGOT = "ingotCopper";
    private static final String NUGGET = "nuggetCopper";

    private CopperRecipes() {}

    static void init() {
        OreDictionary.registerOre("blockCopper", CopperBlocks.full.getStack(0, 1));
        shaped(CopperBlocks.full.getStack(0, 1), "###", "###", "###", '#', INGOT);
        for (int state : new int[] { 0, CopperFamily.WAXED }) GameRegistry
            .addShapelessRecipe(new ItemStack(MaterialItems.copperIngot, 9), CopperBlocks.full.getStack(state, 1));
        for (int state = 0; state < CopperFamily.STATES; state++) addParts(state);
        for (CopperFamily family : CopperBlocks.all()) for (int state = 0; state < CopperFamily.WAXED; state++) {
            ItemStack raw = family.getStack(state, 1);
            GameRegistry.addShapelessRecipe(family.getStack(state | CopperFamily.WAXED, 1), raw, AnimalItems.honeycomb);
        }
        shaped(CopperBlocks.door.getStack(0, 3), "##", "##", "##", '#', INGOT);
        shaped(CopperBlocks.trapdoor.getStack(0, 1), "##", "##", '#', INGOT);
        shaped(CopperBlocks.bars.getStack(0, 16), "###", "###", '#', INGOT);
        shaped(CopperBlocks.chain.getStack(0, 1), "N", "I", "N", 'I', INGOT, 'N', NUGGET);
        shaped(CopperBlocks.rod.getStack(0, 1), "#", "#", "#", '#', INGOT);
        shaped(CopperBlocks.lantern.getStack(0, 1), "XXX", "X#X", "XXX", '#', CopperBlocks.torch, 'X', NUGGET);
        shaped(CopperBlocks.chest.getStack(0, 1), "###", "#X#", "###", '#', INGOT, 'X', Blocks.chest);
        shaped(
            new ItemStack(CopperBlocks.torch, 4),
            "C",
            "X",
            "#",
            'C',
            NUGGET,
            'X',
            new ItemStack(Items.coal, 1, OreDictionary.WILDCARD_VALUE),
            '#',
            "stickWood");
    }

    private static void addParts(int state) {
        ItemStack full = CopperBlocks.full.getStack(state, 1);
        ItemStack cut = CopperBlocks.cut.getStack(state, 1);
        shaped(CopperBlocks.cut.getStack(state, 4), "##", "##", '#', full);
        shaped(CopperBlocks.stairs.getStack(state, 4), "#  ", "## ", "###", '#', cut);
        shaped(CopperBlocks.slab.getStack(state, 6), "###", '#', cut);
        shaped(CopperBlocks.chiseled.getStack(state, 1), "#", "#", '#', CopperBlocks.slab.getStack(state, 1));
        shaped(CopperBlocks.grate.getStack(state, 4), " M ", "M M", " M ", 'M', full);
        shaped(
            CopperBlocks.bulb.getStack(state, 4),
            " C ",
            "CBC",
            " R ",
            'C',
            full,
            'B',
            Items.blaze_rod,
            'R',
            "dustRedstone");
        CuttingRecipes.STONECUTTER.add(full, CopperBlocks.cut.getStack(state, 4));
        CuttingRecipes.STONECUTTER.add(full, CopperBlocks.stairs.getStack(state, 4));
        CuttingRecipes.STONECUTTER.add(full, CopperBlocks.slab.getStack(state, 8));
        CuttingRecipes.STONECUTTER.add(full, CopperBlocks.chiseled.getStack(state, 4));
        CuttingRecipes.STONECUTTER.add(full, CopperBlocks.grate.getStack(state, 4));
        CuttingRecipes.STONECUTTER.add(cut, CopperBlocks.stairs.getStack(state, 1));
        CuttingRecipes.STONECUTTER.add(cut, CopperBlocks.slab.getStack(state, 2));
        CuttingRecipes.STONECUTTER.add(cut, CopperBlocks.chiseled.getStack(state, 1));
    }

    private static void shaped(ItemStack result, Object... recipe) {
        GameRegistry.addRecipe(new ShapedOreRecipe(result, recipe));
    }
}
