package com.marrybye.retromcrenewed.modules.materials;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.common.world.ChestLoot;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

final class MaterialRecipes {

    private static final int NUGGETS = 9;
    private static final float RECYCLING_XP = 0.1F;

    private MaterialRecipes() {}

    static void init() {
        addLoot();
        nuggets(MaterialItems.ironNugget, "nuggetIron", Items.iron_ingot, "ingotIron");
        nuggets(MaterialItems.copperNugget, "nuggetCopper", MaterialItems.copperIngot, "ingotCopper");
        tools(MaterialItems.copper, "ingotCopper");

        GameRegistry.addRecipe(
            new ShapelessOreRecipe(
                MaterialItems.netheriteIngot,
                "scrapNetherite",
                "scrapNetherite",
                "scrapNetherite",
                "scrapNetherite",
                "ingotGold",
                "ingotGold",
                "ingotGold",
                "ingotGold"));
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                new ItemStack(MaterialItems.netheriteUpgrade, 2),
                "#S#",
                "#C#",
                "###",
                '#',
                "gemDiamond",
                'C',
                Blocks.netherrack,
                'S',
                MaterialItems.netheriteUpgrade));
        Item[] diamond = { Items.diamond_sword, Items.diamond_shovel, Items.diamond_pickaxe, Items.diamond_axe,
            Items.diamond_hoe, Items.diamond_helmet, Items.diamond_chestplate, Items.diamond_leggings,
            Items.diamond_boots };
        Item[] netherite = MaterialItems.netherite.all();
        for (int i = 0; i < diamond.length; ++i) {
            SmithingRecipes.add(diamond[i], netherite[i]);
        }
        SmithingRecipes.add(Items.diamond_horse_armor, MaterialItems.netheriteHorseArmor);
        SmithingRecipes.setTemplate(MaterialItems.netheriteUpgrade);

        recycle(MaterialItems.copperNugget, MaterialItems.copper.all());
        recycle(MaterialItems.copperNugget, MaterialItems.copperHorseArmor);
        recycle(
            MaterialItems.ironNugget,
            Items.iron_sword,
            Items.iron_shovel,
            Items.iron_pickaxe,
            Items.iron_axe,
            Items.iron_hoe,
            Items.iron_helmet,
            Items.iron_chestplate,
            Items.iron_leggings,
            Items.iron_boots,
            Items.iron_horse_armor,
            Items.chainmail_helmet,
            Items.chainmail_chestplate,
            Items.chainmail_leggings,
            Items.chainmail_boots);
        recycle(
            Items.gold_nugget,
            Items.golden_sword,
            Items.golden_shovel,
            Items.golden_pickaxe,
            Items.golden_axe,
            Items.golden_hoe,
            Items.golden_helmet,
            Items.golden_chestplate,
            Items.golden_leggings,
            Items.golden_boots,
            Items.golden_horse_armor);
    }

    /** The parts of the tables of 26.4 that are copper horse armour. */
    private static void addLoot() {
        ItemStack armor = new ItemStack(MaterialItems.copperHorseArmor);
        ChestLoot.add(ChestGenHooks.DUNGEON_CHEST, armor, 1, 1, 15 / 144.0D);
        ChestLoot.add(ChestGenHooks.PYRAMID_DESERT_CHEST, armor, 1, 1, 15 / 247.0D);
        ChestLoot.add(ChestGenHooks.PYRAMID_JUNGLE_CHEST, armor, 1, 1, 1 / 89.0D);
        ChestLoot.add(ChestGenHooks.STRONGHOLD_CORRIDOR, armor, 1, 1, 1 / 101.0D);
        ChestLoot.add(ChestLoot.NETHER_FORTRESS, armor, 1, 1, 5 / 78.0D);
    }

    private static void nuggets(Item nugget, String nuggetName, Item ingot, String ingotName) {
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(nugget, NUGGETS), ingotName));
        GameRegistry.addRecipe(new ShapedOreRecipe(ingot, "###", "###", "###", '#', nuggetName));
    }

    private static void tools(MaterialItems.Set set, String ingot) {
        shaped(set.sword, ingot, "#", "#", "/");
        shaped(set.shovel, ingot, "#", "/", "/");
        shaped(set.pickaxe, ingot, "###", " / ", " / ");
        shaped(set.axe, ingot, "##", "#/", " /");
        shaped(set.hoe, ingot, "##", " /", " /");
        shaped(set.armor[0], ingot, "###", "# #");
        shaped(set.armor[1], ingot, "# #", "###", "###");
        shaped(set.armor[2], ingot, "###", "# #", "# #");
        shaped(set.armor[3], ingot, "# #", "# #");
    }

    private static void shaped(Item result, String ingot, String... pattern) {
        Object[] recipe = new Object[pattern.length + 4];
        System.arraycopy(pattern, 0, recipe, 0, pattern.length);
        recipe[pattern.length] = '#';
        recipe[pattern.length + 1] = ingot;
        recipe[pattern.length + 2] = '/';
        recipe[pattern.length + 3] = "stickWood";
        GameRegistry.addRecipe(new ShapedOreRecipe(result, recipe));
    }

    private static void recycle(Item nugget, Item... worn) {
        for (Item item : worn) {
            GameRegistry
                .addSmelting(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(nugget), RECYCLING_XP);
        }
    }
}
