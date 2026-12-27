package com.marrybye.retromcrenewed.common.recipe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** What the composter takes, and how likely it fills up by one level. */
public final class Compostables {

    private static final Map<Item, Float> CHANCES = new HashMap<>();
    private static final Map<Item, Integer> METAS = new HashMap<>();

    static {
        add(Items.wheat_seeds, 0.3F);
        add(Items.pumpkin_seeds, 0.3F);
        add(Items.melon_seeds, 0.3F);
        add(Items.apple, 0.65F);
        add(Items.bread, 0.85F);
        add(Items.baked_potato, 0.85F);
        add(Items.carrot, 0.65F);
        add(Items.potato, 0.65F);
        add(Items.poisonous_potato, 0.65F);
        add(Items.cookie, 0.85F);
        add(Items.cake, 1.0F);
        add(Items.melon, 0.65F);
        add(Items.mushroom_stew, 0.85F);
        add(Items.wheat, 0.65F);
        add(Items.sugar, 0.3F);
        add(Items.reeds, 0.5F);
        add(Items.pumpkin_pie, 1.0F);
        add(Items.fish, 0.3F);
        add(Items.rotten_flesh, 0.3F);
        add(Items.egg, 0.3F);
        add(Items.dye, 0.3F, 3);
        addItem(Item.getItemFromBlock(Blocks.sapling), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.leaves), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.leaves2), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.tallgrass), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.yellow_flower), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.red_flower), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.red_mushroom), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.brown_mushroom), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.cactus), 0.5F, -1);
        addItem(Item.getItemFromBlock(Blocks.deadbush), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.hay_block), 0.85F, -1);
        addItem(Item.getItemFromBlock(Blocks.melon_block), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.pumpkin), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.double_plant), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.waterlily), 0.65F, -1);
    }

    /** Lets the composter take an item. */
    public static void add(Item item, float chance) {
        CHANCES.put(item, chance);
    }

    private static void add(Item item, float chance, int meta) {
        CHANCES.put(item, chance);
        METAS.put(item, meta);
    }

    private static void addItem(Item item, float chance, int meta) {
        if (item != null) {
            CHANCES.put(item, chance);
            if (meta >= 0) {
                METAS.put(item, meta);
            }
        }
    }

    private Compostables() {}

    public static float getChance(ItemStack stack) {
        if (stack == null) {
            return 0.0F;
        }
        Integer requiredMeta = METAS.get(stack.getItem());
        if (requiredMeta != null && requiredMeta >= 0 && stack.getItemDamage() != requiredMeta) {
            return 0.0F;
        }
        Float chance = CHANCES.get(stack.getItem());
        if (chance == null && Block.getBlockFromItem(stack.getItem()) != Blocks.air) {
            chance = CHANCES.get(Item.getItemFromBlock(Block.getBlockFromItem(stack.getItem())));
        }
        return chance != null ? chance : 0.0F;
    }
}
