package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class ItemStackSet {

    private final ItemStackMap<Boolean> items = new ItemStackMap<>();

    public void add(ItemStack item) {
        this.items.put(item, true);
    }

    public ItemStackSet with(ItemStack... items) {
        for (ItemStack item : items) this.add(item);
        return this;
    }

    public ItemStackSet with(Item... items) {
        for (Item item : items) this.add(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
        return this;
    }

    public boolean contains(ItemStack item) {
        return this.items.get(item) != null;
    }

    public void remove(ItemStack item) {
        this.items.remove(item);
    }

    public void clear() {
        this.items.clear();
    }

    public List<ItemStack> keys() {
        return this.items.keys();
    }

    public List<ItemStack> values() {
        return this.items.keys();
    }
}
