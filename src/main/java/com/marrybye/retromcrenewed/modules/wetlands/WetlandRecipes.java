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
        GameRegistry.addRecipe(
            new ItemStack(WetlandBlocks.mudBrickStairs, 4),
            "B  ",
            "BB ",
            "BBB",
            'B',
            WetlandBlocks.mudBricks);
        GameRegistry.addRecipe(new ItemStack(WetlandBlocks.mudBrickSlab, 6, 0), "BBB", 'B', WetlandBlocks.mudBricks);
        GameRegistry
            .addRecipe(new ItemStack(WetlandBlocks.mudBrickWall, 6), "BBB", "BBB", 'B', WetlandBlocks.mudBricks);

        GameRegistry.addShapelessRecipe(new ItemStack(WetlandBlocks.mangrovePlanks, 4), WetlandBlocks.mangroveLog);
        GameRegistry
            .addShapelessRecipe(new ItemStack(WetlandBlocks.mangrovePlanks, 4), WetlandBlocks.strippedMangroveLog);
        GameRegistry.addRecipe(
            new ItemStack(WetlandBlocks.mangroveStairs, 4),
            "P  ",
            "PP ",
            "PPP",
            'P',
            WetlandBlocks.mangrovePlanks);
        GameRegistry
            .addRecipe(new ItemStack(WetlandBlocks.mangroveSlab, 6, 0), "PPP", 'P', WetlandBlocks.mangrovePlanks);
        GameRegistry.addRecipe(
            new ItemStack(WetlandBlocks.mangroveFence, 3),
            "P#P",
            "P#P",
            'P',
            WetlandBlocks.mangrovePlanks,
            '#',
            Items.stick);
        GameRegistry.addRecipe(
            new ItemStack(WetlandBlocks.mangroveFenceGate),
            "#P#",
            "#P#",
            'P',
            WetlandBlocks.mangrovePlanks,
            '#',
            Items.stick);
        GameRegistry.addRecipe(
            new ItemStack(WetlandItems.mangroveDoor, 3),
            "PP",
            "PP",
            "PP",
            'P',
            WetlandBlocks.mangrovePlanks);
        GameRegistry.addRecipe(
            new ItemStack(WetlandBlocks.mangroveTrapdoor, 2),
            "PPP",
            "PPP",
            'P',
            WetlandBlocks.mangrovePlanks);

        OreDictionary.registerOre("logWood", new ItemStack(WetlandBlocks.mangroveLog));
        OreDictionary.registerOre("logWood", new ItemStack(WetlandBlocks.strippedMangroveLog));
        OreDictionary.registerOre("plankWood", new ItemStack(WetlandBlocks.mangrovePlanks));
        OreDictionary.registerOre("treeLeaves", new ItemStack(WetlandBlocks.mangroveLeaves));
        OreDictionary.registerOre("treeSapling", new ItemStack(WetlandBlocks.mangrovePropagule, 1, 0));
        GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == WetlandItems.mangrovePropagule ? 100 : 0);
    }
}
