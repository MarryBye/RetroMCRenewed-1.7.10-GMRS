package com.marrybye.retromcrenewed.modules.workstations.recipe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.item.OreNames;

/** The upgrade template, an item of diamond and an ingot of netherite. */
final class NetheriteUpgrade implements SmithingRecipe {

    private static final String INGOT = "ingotNetherite";

    final Map<Item, Item> results = new HashMap<>();
    Item template;

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() == this.template;
    }

    @Override
    public boolean isBase(ItemStack stack) {
        return this.results.containsKey(stack.getItem());
    }

    @Override
    public boolean isAddition(ItemStack stack) {
        return OreNames.is(stack, INGOT);
    }

    /** The upgrade keeps the damage, enchantments and name of the base item. */
    @Override
    public ItemStack craft(ItemStack template, ItemStack base, ItemStack addition) {
        ItemStack result = new ItemStack(this.results.get(base.getItem()), 1, base.getItemDamage());
        if (base.hasTagCompound()) result.setTagCompound(
            (NBTTagCompound) base.getTagCompound()
                .copy());
        return result;
    }
}
