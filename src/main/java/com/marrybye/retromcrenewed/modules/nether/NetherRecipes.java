package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

/** The recipes of 26.4 for the blocks of this module. */
final class NetherRecipes {

    private static final int ANY = OreDictionary.WILDCARD_VALUE;
    private static final int CHISELED = 3;
    private static final int NETHER_BRICK_SLAB = 6;
    private static final String[] BLACKSTONES = { "blackstone", "polished_blackstone", "polished_blackstone_bricks" };

    private NetherRecipes() {}

    static void init() {
        add("netherite_block", 1, "###", "###", "###", '#', MaterialItems.netheriteIngot);
        GameRegistry.addShapelessRecipe(new ItemStack(MaterialItems.netheriteIngot, 9), NetherBlocks.netheriteBlock);
        GameRegistry.addSmelting(NetherBlocks.ancientDebris, new ItemStack(MaterialItems.netheriteScrap), 2);
        GameRegistry.addSmelting(NetherBlocks.netherGoldOre, new ItemStack(Items.gold_ingot), 1);

        square("blackstone", "polished_blackstone");
        square("polished_blackstone", "polished_blackstone_bricks");
        square("basalt", "polished_basalt");
        add("quartz_bricks", 4, "##", "##", '#', new ItemStack(Blocks.quartz_block, 1, 0));
        add("chiseled_polished_blackstone", 1, "#", "#", '#', get("polished_blackstone_slab"));
        add("chiseled_nether_bricks", 1, "#", "#", '#', new ItemStack(Blocks.stone_slab, 1, NETHER_BRICK_SLAB));
        add("red_nether_bricks", 1, "NW", "WN", 'N', Items.netherbrick, 'W', Items.nether_wart);
        add("nether_brick_wall", 6, "###", "###", '#', Blocks.nether_brick);
        add("nether_wart_block", 1, "###", "###", "###", '#', Items.nether_wart);
        add("polished_blackstone_button", 1, "#", '#', get("polished_blackstone"));
        add("polished_blackstone_pressure_plate", 1, "##", '#', get("polished_blackstone"));
        add("smooth_quartz_stairs", 4, "#  ", "## ", "###", '#', get("smooth_quartz"));
        add("smooth_quartz_slab", 6, "###", '#', get("smooth_quartz"));
        smelt(get("polished_blackstone_bricks"), "cracked_polished_blackstone_bricks");
        smelt(new ItemStack(Blocks.nether_brick), "cracked_nether_bricks");
        smelt(get("basalt"), "smooth_basalt");
        smelt(new ItemStack(Blocks.quartz_block, 1, 0), "smooth_quartz");

        add("iron_chain", 1, "N", "I", "N", 'N', "nuggetIron", 'I', "ingotIron");
        add("lodestone", 1, "SSS", "S#S", "SSS", 'S', new ItemStack(Blocks.stonebrick, 1, CHISELED), '#', "ingotIron");
        add("respawn_anchor", 1, "OOO", "GGG", "OOO", 'O', get("crying_obsidian"), 'G', Blocks.glowstone);
        add("dried_ghast", 1, "TTT", "TST", "TTT", 'T', Items.ghast_tear, 'S', Blocks.soul_sand);
        for (int color = 0; color < DyeColors.COUNT; ++color) {
            ItemStack harness = new ItemStack(NetherBlocks.harness, 1, color);
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    harness,
                    "LLL",
                    "G#G",
                    'L',
                    Items.leather,
                    'G',
                    "blockGlassColorless",
                    '#',
                    new ItemStack(Blocks.wool, 1, color)));
            GameRegistry.addRecipe(
                new ShapelessOreRecipe(harness, new ItemStack(NetherBlocks.harness, 1, ANY), DyeColors.getOre(color)));
        }
        add("soul_lantern", 1, "XXX", "X#X", "XXX", 'X', "nuggetIron", '#', get("soul_torch"));
        ItemStack coal = new ItemStack(Items.coal, 1, ANY);
        for (Block soul : new Block[] { Blocks.soul_sand, NetherBlocks.soulSoil }) {
            add("soul_torch", 4, "X", "#", "S", 'X', coal, '#', "stickWood", 'S', soul);
            add("soul_campfire", 1, " S ", "S#S", "LLL", 'S', "stickWood", '#', soul, 'L', "logWood");
        }
        GameRegistry.addShapedRecipe(
            new ItemStack(NetherBlocks.warpedFungusOnAStick),
            "R ",
            " F",
            'R',
            Items.fishing_rod,
            'F',
            get("warped_fungus"));
        BuildingParts.addStoneTools(new ItemStack(NetherBlocks.blackstone));
        addStonecutting();
        addCompost();
    }

    private static void addStonecutting() {
        for (int from = 0; from < BLACKSTONES.length; ++from) {
            ItemStack input = get(BLACKSTONES[from]);
            for (int to = from + 1; to < BLACKSTONES.length; ++to) {
                CuttingRecipes.STONECUTTER.add(input, get(BLACKSTONES[to]));
                BuildingParts.cut(input, BLACKSTONES[to].replace("bricks", "brick"));
            }
            if (from < 2) CuttingRecipes.STONECUTTER.add(input, get("chiseled_polished_blackstone"));
        }
        CuttingRecipes.STONECUTTER.add(get("basalt"), get("polished_basalt"));
        ItemStack brick = new ItemStack(Blocks.nether_brick);
        CuttingRecipes.STONECUTTER.add(brick, get("chiseled_nether_bricks"));
        CuttingRecipes.STONECUTTER.add(brick, get("nether_brick_wall"));
        CuttingRecipes.STONECUTTER.add(new ItemStack(Blocks.quartz_block, 1, 0), get("quartz_bricks"));
        BuildingParts.cut(get("smooth_quartz"), "smooth_quartz");
    }

    private static void addCompost() {
        compost(0.5F, "nether_sprouts", "weeping_vines", "twisting_vines");
        compost(0.65F, "crimson_fungus", "warped_fungus", "crimson_roots", "warped_roots", "shroomlight");
        compost(0.85F, "nether_wart_block", "warped_wart_block");
    }

    private static void compost(float chance, String... names) {
        for (String name : names) BlockComposter.addCompost(get(name).getItem(), chance);
    }

    private static ItemStack get(String name) {
        return ModernBlocks.getStack(name, 1);
    }

    private static void add(String result, int count, Object... recipe) {
        GameRegistry.addRecipe(new ShapedOreRecipe(ModernBlocks.getStack(result, count), recipe));
    }

    private static void square(String from, String to) {
        add(to, 4, "##", "##", '#', get(from));
    }

    private static void smelt(ItemStack input, String result) {
        GameRegistry.addSmelting(input, get(result), 0.1F);
    }
}
