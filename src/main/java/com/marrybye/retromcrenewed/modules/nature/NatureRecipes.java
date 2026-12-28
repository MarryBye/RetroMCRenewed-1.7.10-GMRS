package com.marrybye.retromcrenewed.modules.nature;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.recipe.Compostables;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.ModernToolHandler;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

final class NatureRecipes {

    private static final int CHARCOAL = 1;
    private static final int PINK = 9;
    private static final int YELLOW = 11;

    private NatureRecipes() {}

    static void init() {
        ItemStack slab = get("bamboo_slab", 1);
        ItemStack mosaic = get("bamboo_mosaic", 1);
        GameRegistry.addShapelessRecipe(
            get("bamboo_block", 1),
            new Object[] { NatureBlocks.bamboo, NatureBlocks.bamboo, NatureBlocks.bamboo, NatureBlocks.bamboo,
                NatureBlocks.bamboo, NatureBlocks.bamboo, NatureBlocks.bamboo, NatureBlocks.bamboo,
                NatureBlocks.bamboo });
        GameRegistry.addRecipe(new ItemStack(Items.stick), "#", "#", '#', NatureBlocks.bamboo);
        GameRegistry.addRecipe(mosaic, "#", "#", '#', slab);
        GameRegistry.addRecipe(get("bamboo_mosaic_slab", 6), "###", '#', mosaic);
        GameRegistry.addRecipe(get("bamboo_mosaic_stairs", 4), "#  ", "## ", "###", '#', mosaic);

        ModernToolHandler.addStripped(WetlandBlocks.mangroveLog, WetlandBlocks.strippedMangroveLog);
        for (String prefix : new String[] { "", "stripped_" }) {
            Block log = prefix.isEmpty() ? WetlandBlocks.mangroveLog : WetlandBlocks.strippedMangroveLog;
            ItemStack wood = get(prefix + "mangrove_wood", 1);
            GameRegistry.addRecipe(get(prefix + "mangrove_wood", 3), "##", "##", '#', log);
            GameRegistry.addShapelessRecipe(ModernBlocks.getStack("mangrove_planks", 4), wood);
            OreDictionary.registerOre("logWood", wood);
            for (String burnt : new String[] { "mangrove_wood", "cherry_log", "cherry_wood", "poplar_log",
                "poplar_wood" })
                GameRegistry.addSmelting(get(prefix + burnt, 1), new ItemStack(Items.coal, 1, CHARCOAL), 0.15F);
        }
        ModernToolHandler.addEarth(CaveBlocks.rootedDirt);

        for (Block leaves : new Block[] { Blocks.leaves, Blocks.leaves2, NatureBlocks.cherryLeaves,
            NatureBlocks.poplarLeaves, WetlandBlocks.mangroveLeaves })
            GameRegistry.addSmelting(leaves, new ItemStack(NatureBlocks.leafLitter), 0.1F);

        dye(NatureBlocks.cornflower, ModernItems.find("blue_dye", 1));
        dye(NatureBlocks.lilyOfTheValley, ModernItems.find("white_dye", 1));
        dye(NatureBlocks.witherRose, ModernItems.find("black_dye", 1));
        dye(NatureBlocks.pinkPetals, new ItemStack(Items.dye, 1, PINK));
        dye(NatureBlocks.cactusFlower, new ItemStack(Items.dye, 1, PINK));
        dye(NatureBlocks.wildflowers, new ItemStack(Items.dye, 1, YELLOW));

        OreDictionary.registerOre("treeSapling", NatureBlocks.cherrySapling);
        OreDictionary.registerOre("treeLeaves", NatureBlocks.cherryLeaves);
        OreDictionary.registerOre("treeSapling", NatureBlocks.poplarSapling);
        OreDictionary
            .registerOre("treeLeaves", new ItemStack(NatureBlocks.poplarLeaves, 1, OreDictionary.WILDCARD_VALUE));
        GameRegistry.addShapelessRecipe(
            ModernItems.find("rabbit_stew", 1),
            Items.baked_potato,
            ModernItems.getItem("cooked_rabbit"),
            Items.bowl,
            Items.carrot,
            NatureBlocks.shelfMushroom);
        addAmethyst();
        addCandles();
        addCompost();
    }

    private static void addCandles() {
        GameRegistry.addRecipe(
            new ItemStack(NatureBlocks.candle),
            "S",
            "H",
            'S',
            Items.string,
            'H',
            ModernItems.getItem("honeycomb"));
        for (int color = 0; color < DyeColors.COUNT; color++) GameRegistry.addRecipe(
            new ShapelessOreRecipe(
                new ItemStack(NatureBlocks.candle, 1, color + 1),
                new ItemStack(NatureBlocks.candle),
                DyeColors.getOre(color)));
        GameRegistry.addRecipe(
            new ItemStack(NatureBlocks.scaffolding, 6),
            "I~I",
            "I I",
            "I I",
            'I',
            NatureBlocks.bamboo,
            '~',
            Items.string);
    }

    private static void addAmethyst() {
        ItemStack shard = new ItemStack(NatureItems.amethystShard);
        GameRegistry.addRecipe(get("amethyst_block", 1), "##", "##", '#', shard);
        GameRegistry.addRecipe(get("tinted_glass", 2), " # ", "#G#", " # ", '#', shard, 'G', Blocks.glass);
        // With the copper of any mod.
        GameRegistry
            .addRecipe(new ShapedOreRecipe(NatureItems.spyglass, "#", "X", "X", '#', shard, 'X', "ingotCopper"));
    }

    private static ItemStack get(String name, int count) {
        return ModernBlocks.getStack(name, count);
    }

    private static void dye(Block flower, ItemStack dye) {
        GameRegistry.addShapelessRecipe(dye, flower);
    }

    private static void addCompost() {
        compost(
            0.3F,
            NatureBlocks.cherryLeaves,
            NatureBlocks.cherrySapling,
            NatureBlocks.poplarLeaves,
            NatureBlocks.poplarSapling,
            NatureBlocks.redShrub,
            NatureBlocks.pinkPetals,
            NatureBlocks.wildflowers,
            NatureBlocks.leafLitter,
            NatureBlocks.bush,
            NatureBlocks.fireflyBush,
            NatureBlocks.shortDryGrass,
            NatureBlocks.tallDryGrass,
            NatureBlocks.cactusFlower);
        compost(
            0.65F,
            NatureBlocks.cornflower,
            NatureBlocks.lilyOfTheValley,
            NatureBlocks.witherRose,
            NatureBlocks.shelfMushroom);
    }

    private static void compost(float chance, Block... plants) {
        for (Block plant : plants) Compostables.add(Item.getItemFromBlock(plant), chance);
    }

    /** FuelValues. */
    static int getBurnTime(Item item) {
        if (item == Item.getItemFromBlock(NatureBlocks.bamboo)
            || item == Item.getItemFromBlock(NatureBlocks.scaffolding)) return 50;
        if (item == Item.getItemFromBlock(NatureBlocks.leafLitter)
            || item == Item.getItemFromBlock(NatureBlocks.shortDryGrass)
            || item == Item.getItemFromBlock(NatureBlocks.tallDryGrass)
            || item == Item.getItemFromBlock(NatureBlocks.bush)) return 100;
        return item == Item.getItemFromBlock(NatureBlocks.cherrySapling)
            || item == Item.getItemFromBlock(NatureBlocks.poplarSapling) ? 100 : 0;
    }
}
