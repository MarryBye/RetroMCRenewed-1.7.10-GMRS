package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemStackMap<T> {

    private static final class Entry<T> {

        final ItemStack key;
        T value;

        Entry(ItemStack key, T value) {
            this.key = key;
            this.value = value;
        }
    }

    private final Map<Item, List<Entry<T>>> entries = new HashMap<>();

    private Entry<T> find(ItemStack key) {
        if (key == null || key.getItem() == null) return null;
        for (Entry<T> entry : this.entries.getOrDefault(key.getItem(), new ArrayList<>()))
            if (NEIServerUtils.areStacksSameTypeCrafting(entry.key, key)) return entry;
        return null;
    }

    public T get(ItemStack key) {
        Entry<T> entry = this.find(key);
        return entry == null ? null : entry.value;
    }

    public void put(ItemStack key, T value) {
        if (key == null || key.getItem() == null) return;
        Entry<T> entry = this.find(key);
        if (entry != null) entry.value = value;
        else this.entries.computeIfAbsent(key.getItem(), item -> new ArrayList<>())
            .add(new Entry<>(key, value));
    }

    public void clear() {
        this.entries.clear();
    }

    public T remove(ItemStack key) {
        Entry<T> entry = this.find(key);
        if (entry == null) return null;
        this.entries.get(key.getItem())
            .remove(entry);
        return entry.value;
    }

    public List<ItemStack> keys() {
        List<ItemStack> keys = new ArrayList<>();
        for (List<Entry<T>> list : this.entries.values()) for (Entry<T> entry : list) keys.add(entry.key);
        return keys;
    }

    public List<T> values() {
        List<T> values = new ArrayList<>();
        for (List<Entry<T>> list : this.entries.values()) for (Entry<T> entry : list) values.add(entry.value);
        return values;
    }
}
