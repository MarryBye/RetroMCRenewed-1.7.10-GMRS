package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;
import com.marrybye.retromcrenewed.modules.workstations.recipe.StonecutterRecipes;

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
        addTools();
        addStonecutting();
        addCompost();
    }

    /** The tag stone_tool_materials and stone_crafting_materials. */
    private static void addTools() {
        Object stone = NetherBlocks.blackstone;
        tool(Items.stone_sword, stone, "#", "#", "/");
        tool(Items.stone_shovel, stone, "#", "/", "/");
        tool(Items.stone_pickaxe, stone, "###", " / ", " / ");
        tool(Items.stone_axe, stone, "##", "#/", " /");
        tool(Items.stone_hoe, stone, "##", " /", " /");
        GameRegistry.addRecipe(new ItemStack(Blocks.furnace), "###", "# #", "###", '#', stone);
        GameRegistry.addRecipe(new ItemStack(Items.brewing_stand), " / ", "###", '#', stone, '/', Items.blaze_rod);
    }

    private static void tool(Item result, Object stone, String... pattern) {
        GameRegistry.addRecipe(new ShapedOreRecipe(result, pattern, '#', stone, '/', "stickWood"));
    }

    private static void addStonecutting() {
        for (int from = 0; from < BLACKSTONES.length; ++from) {
            ItemStack input = get(BLACKSTONES[from]);
            for (int to = from + 1; to < BLACKSTONES.length; ++to) {
                StonecutterRecipes.add(input, get(BLACKSTONES[to]));
                BuildingParts.cut(input, BLACKSTONES[to].replace("bricks", "brick"));
            }
            if (from < 2) StonecutterRecipes.add(input, get("chiseled_polished_blackstone"));
        }
        StonecutterRecipes.add(get("basalt"), get("polished_basalt"));
        ItemStack brick = new ItemStack(Blocks.nether_brick);
        StonecutterRecipes.add(brick, get("chiseled_nether_bricks"));
        StonecutterRecipes.add(brick, get("nether_brick_wall"));
        StonecutterRecipes.add(new ItemStack(Blocks.quartz_block, 1, 0), get("quartz_bricks"));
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
