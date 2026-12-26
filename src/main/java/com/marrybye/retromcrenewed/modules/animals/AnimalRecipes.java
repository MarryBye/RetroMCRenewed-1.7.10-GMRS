package com.marrybye.retromcrenewed.modules.animals;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.animals.item.WolfArmorDyeing;
import com.marrybye.retromcrenewed.modules.potions.Brewing;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

import cpw.mods.fml.common.registry.GameRegistry;

final class AnimalRecipes {

    private AnimalRecipes() {}

    static void init() {
        GameRegistry.addSmelting(AnimalItems.rabbit, new ItemStack(AnimalItems.cookedRabbit), 0.35F);
        GameRegistry.addSmelting(AnimalItems.mutton, new ItemStack(AnimalItems.cookedMutton), 0.35F);
        for (Block mushroom : new Block[] { Blocks.red_mushroom, Blocks.brown_mushroom })
            GameRegistry.addShapelessRecipe(
                new ItemStack(AnimalItems.rabbitStew),
                Items.baked_potato,
                AnimalItems.cookedRabbit,
                Items.bowl,
                Items.carrot,
                mushroom);
        // The recipe with a slime ball stays.
        GameRegistry.addShapedRecipe(new ItemStack(Items.lead, 2), "~~ ", "~~ ", "  ~", '~', Items.string);
        addSaddlebags();
        GameRegistry.addShapedRecipe(
            new ItemStack(AnimalItems.wolfArmor),
            "X  ",
            "XXX",
            "X X",
            'X',
            AnimalItems.armadilloScute);
        GameRegistry.addRecipe(new WolfArmorDyeing());
        square(Items.leather, AnimalItems.rabbitHide);
        square(AnimalItems.honeyBlock, AnimalItems.honeyBottle);
        square(AnimalItems.honeycombBlock, AnimalItems.honeycomb);
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                AnimalItems.beehive,
                "PPP",
                "HHH",
                "PPP",
                'P',
                "plankWood",
                'H',
                AnimalItems.honeycomb));
        GameRegistry.addShapelessRecipe(
            new ItemStack(AnimalItems.honeyBottle, 4),
            AnimalItems.honeyBlock,
            Items.glass_bottle,
            Items.glass_bottle,
            Items.glass_bottle,
            Items.glass_bottle);
        GameRegistry.addShapelessRecipe(new ItemStack(Items.sugar, 3), AnimalItems.honeyBottle);
        Brewing
            .addPotion(AnimalItems.rabbitFoot, PotionType.LEAPING, PotionType.LONG_LEAPING, PotionType.STRONG_LEAPING);
    }

    /** Two bags on a strap. Another dye colours them again. */
    private static void addSaddlebags() {
        for (int color = 0; color < DyeColors.COUNT; color++) {
            ItemStack bags = new ItemStack(AnimalItems.saddlebags, 1, color);
            GameRegistry.addShapedRecipe(
                bags,
                "SLS",
                "LWL",
                "L L",
                'S',
                Items.string,
                'L',
                Items.leather,
                'W',
                new ItemStack(Blocks.wool, 1, color));
            GameRegistry.addRecipe(
                new ShapelessOreRecipe(
                    bags,
                    new ItemStack(AnimalItems.saddlebags, 1, OreDictionary.WILDCARD_VALUE),
                    DyeColors.getOre(color)));
        }
    }

    private static void square(Object result, Item part) {
        ItemStack stack = result instanceof Block block ? new ItemStack(block) : new ItemStack((Item) result);
        GameRegistry.addRecipe(stack, "##", "##", '#', part);
    }
}
