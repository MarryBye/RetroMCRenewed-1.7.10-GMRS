package com.marrybye.retromcrenewed.modules.workstations.recipe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Diamond to netherite upgrades of the smithing table (1.16-1.19 rules: no template). The mod has no netherite
 * yet, so the list stays empty until {@link #add} is called.
 */
public final class SmithingRecipes {

    private static final String NETHERITE_INGOT = "ingotNetherite";
    private static final Map<Item, Item> UPGRADES = new HashMap<Item, Item>();

    private SmithingRecipes() {}

    public static void add(Item base, Item result) {
        UPGRADES.put(base, result);
    }

    public static boolean hasRecipes() {
        return !UPGRADES.isEmpty();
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
    public static ItemStack getResult(ItemStack base, ItemStack material) {
        if (!isUpgradeable(base) || !isUpgradeMaterial(material)) {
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
