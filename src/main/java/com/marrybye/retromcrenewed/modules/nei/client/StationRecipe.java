package com.marrybye.retromcrenewed.modules.nei.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * One page of a station: what can lie in each slot and what comes of it. If there are several results, every slot has
 * either as many stacks, which belong together, or a single one. With one result all stacks of a slot do the same.
 */
final class StationRecipe {

    final List<ItemStack[]> inputs;
    final ItemStack[] outputs;
    /** Shown below the arrow, or null. */
    final String note;

    StationRecipe(List<ItemStack[]> inputs, ItemStack[] outputs, String note) {
        this.inputs = inputs;
        this.outputs = outputs;
        this.note = note;
    }

    static StationRecipe of(ItemStack output, ItemStack... inputs) {
        List<ItemStack[]> slots = new ArrayList<>();
        for (ItemStack input : inputs) slots.add(input == null ? null : new ItemStack[] { input });
        return new StationRecipe(slots, new ItemStack[] { output }, null);
    }

    static boolean isSameItem(ItemStack one, ItemStack other) {
        if (one == null || other == null || one.getItem() != other.getItem()) return false;
        return one.getItemDamage() == other.getItemDamage() || one.getItemDamage() == OreDictionary.WILDCARD_VALUE
            || other.getItemDamage() == OreDictionary.WILDCARD_VALUE
            || one.isItemStackDamageable();
    }

    /** What a recipe says about names, patterns and potions has to be there; everything else may be there. */
    private static boolean fits(ItemStack own, ItemStack wanted) {
        return isSameItem(own, wanted)
            && (!own.hasTagCompound() || Objects.equals(own.getTagCompound(), wanted.getTagCompound()));
    }

    /** The part of this recipe that makes an item, or null. */
    StationRecipe making(ItemStack result) {
        return this.keep(this.outputs, result, true);
    }

    /** The part of this recipe that takes an item, or null. */
    StationRecipe using(ItemStack ingredient) {
        for (ItemStack[] slot : this.inputs) {
            StationRecipe part = slot == null ? null
                : this.keep(slot, ingredient, slot.length == this.outputs.length && slot.length > 1);
            if (part != null) return part;
        }
        return null;
    }

    private StationRecipe keep(ItemStack[] stacks, ItemStack wanted, boolean together) {
        int[] indices = new int[stacks.length];
        int count = 0;
        for (int i = 0; i < stacks.length; i++) if (fits(stacks[i], wanted)) indices[count++] = i;
        if (count == 0) return null;
        if (count == stacks.length) return this;
        int[] kept = Arrays.copyOf(indices, count);
        List<ItemStack[]> slots = new ArrayList<>();
        for (ItemStack[] slot : this.inputs) {
            boolean choose = slot == stacks || together && slot != null && slot.length == stacks.length;
            slots.add(choose ? choose(slot, kept) : slot);
        }
        return new StationRecipe(slots, together ? choose(this.outputs, kept) : this.outputs, this.note);
    }

    private static ItemStack[] choose(ItemStack[] stacks, int[] indices) {
        ItemStack[] chosen = new ItemStack[indices.length];
        for (int i = 0; i < indices.length; i++) chosen[i] = stacks[indices[i]];
        return chosen;
    }
}
