package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.GameRegistry;

final class WetlandRecipes {

    private WetlandRecipes() {}

    static void register() {
        GameRegistry.addShapelessRecipe(
            new ItemStack(WetlandBlocks.muddyMangroveRoots),
            WetlandBlocks.mud,
            WetlandBlocks.mangroveRoots);
        FurnaceRecipes.smelting()
            .func_151393_a(WetlandBlocks.mangroveLog, new ItemStack(Items.coal, 1, 1), 0.15F);
        FurnaceRecipes.smelting()
            .func_151393_a(WetlandBlocks.strippedMangroveLog, new ItemStack(Items.coal, 1, 1), 0.15F);
        GameRegistry.addShapelessRecipe(new ItemStack(WetlandBlocks.packedMud), WetlandBlocks.mud, Items.wheat);
        GameRegistry.addRecipe(new ItemStack(WetlandBlocks.mudBricks, 4), "##", "##", '#', WetlandBlocks.packedMud);

        ItemStack planks = WetlandBlocks.mangrovePlanks.copy();
        planks.stackSize = 4;
        GameRegistry.addShapelessRecipe(planks, WetlandBlocks.mangroveLog);
        GameRegistry.addShapelessRecipe(planks, WetlandBlocks.strippedMangroveLog);

        OreDictionary.registerOre("logWood", new ItemStack(WetlandBlocks.mangroveLog));
        OreDictionary.registerOre("logWood", new ItemStack(WetlandBlocks.strippedMangroveLog));
        OreDictionary.registerOre("plankWood", WetlandBlocks.mangrovePlanks);
        OreDictionary.registerOre("treeLeaves", new ItemStack(WetlandBlocks.mangroveLeaves));
        OreDictionary.registerOre("treeSapling", new ItemStack(WetlandBlocks.mangrovePropagule, 1, 0));
        GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == WetlandItems.mangrovePropagule ? 100 : 0);
    }
}
