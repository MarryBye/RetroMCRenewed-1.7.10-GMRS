package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.ItemFilter;

public class ItemList {

    public static volatile List<ItemStack> items = new ArrayList<>();
    public static volatile ListMultimap<Item, ItemStack> itemMap = ArrayListMultimap.create();
    public static final List<ItemFilter.ItemFilterProvider> itemFilterers = new ArrayList<>();
}
