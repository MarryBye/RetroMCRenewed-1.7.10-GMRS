package com.marrybye.retromcrenewed.modules.workstations.recipe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

/** Upgrades of the smithing table: a template, the item of diamond and an ingot of netherite. */
public final class SmithingRecipes {

    private static final String NETHERITE_INGOT = "ingotNetherite";
    private static final Map<Item, Item> UPGRADES = new HashMap<Item, Item>();
    private static Item template;

    private SmithingRecipes() {}

    public static void add(Item base, Item result) {
        UPGRADES.put(base, result);
    }

    /** The item that every upgrade needs besides the ingot. */
    public static void setTemplate(Item item) {
        template = item;
    }

    public static boolean isTemplate(ItemStack stack) {
        return stack != null && stack.getItem() == template;
    }

    public static boolean isUpgradeable(ItemStack stack) {
        return stack != null && UPGRADES.containsKey(stack.getItem());
    }

    public static boolean isUpgradeMaterial(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        for (ItemStack ingot : OreDictionary.getOres(NETHERITE_INGOT)) {
            if (OreDictionary.itemMatches(ingot, stack, false)) {
                return true;
            }
        }
        return false;
    }

    /** The upgrade keeps the damage, enchantments and name of the base item. */
    public static ItemStack getResult(ItemStack template, ItemStack base, ItemStack material) {
        if (!isTemplate(template) || !isUpgradeable(base) || !isUpgradeMaterial(material)) {
            return null;
        }
        ItemStack result = new ItemStack(UPGRADES.get(base.getItem()), 1, base.getItemDamage());
        if (base.hasTagCompound()) {
            result.setTagCompound(
                (NBTTagCompound) base.getTagCompound()
                    .copy());
        }
        return result;
    }
}
