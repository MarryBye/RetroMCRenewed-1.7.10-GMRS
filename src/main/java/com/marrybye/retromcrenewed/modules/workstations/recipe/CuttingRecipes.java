package com.marrybye.retromcrenewed.modules.workstations.recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** What the stonecutter and the sawmill make out of one item. */
public final class CuttingRecipes {

    public static final CuttingRecipes STONECUTTER = new CuttingRecipes();
    public static final CuttingRecipes SAWMILL = new CuttingRecipes();

    private final Map<Item, Map<Integer, List<ItemStack>>> recipes = new HashMap<>();
    /** Recipes for items whose damage depends on the world. */
    private final List<Function<ItemStack, List<ItemStack>>> sources = new ArrayList<>();

    private CuttingRecipes() {}

    public static void init() {
        STONECUTTER.add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stonebrick, 1, 0));
        STONECUTTER.add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_slab, 2, 0));
        STONECUTTER.add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_slab, 2, 5));
        STONECUTTER.add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_brick_stairs, 1, 0));

        STONECUTTER.add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.stone_slab, 2, 3));
        STONECUTTER.add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.stone_stairs));
        STONECUTTER.add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.cobblestone_wall, 1, 0));
        STONECUTTER.add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.stonebrick, 1, 0));

        STONECUTTER.add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stone_slab, 2, 5));
        STONECUTTER.add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stone_brick_stairs));
        STONECUTTER.add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stonebrick, 1, 3));
        STONECUTTER.add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stonebrick, 1, 1));
        STONECUTTER.add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stonebrick, 1, 2));

        STONECUTTER.add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.sandstone, 1, 1));
        STONECUTTER.add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.sandstone, 1, 2));
        STONECUTTER.add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.stone_slab, 2, 1));
        STONECUTTER.add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.sandstone_stairs));

        STONECUTTER.add(new ItemStack(Blocks.brick_block), new ItemStack(Blocks.stone_slab, 2, 4));
        STONECUTTER.add(new ItemStack(Blocks.brick_block), new ItemStack(Blocks.brick_stairs));
        STONECUTTER.add(new ItemStack(Blocks.nether_brick), new ItemStack(Blocks.stone_slab, 2, 6));
        STONECUTTER.add(new ItemStack(Blocks.nether_brick), new ItemStack(Blocks.nether_brick_stairs));
        STONECUTTER.add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.stone_slab, 2, 7));
        STONECUTTER.add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.quartz_stairs));
        STONECUTTER.add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.quartz_block, 1, 2));
        STONECUTTER.add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.quartz_block, 1, 1));
    }

    /** Modules add the recipes of their own blocks. Does nothing when one of the stacks is null. */
    public void add(ItemStack input, ItemStack output) {
        if (input == null || output == null) return;
        addTo(
            this.recipes.computeIfAbsent(input.getItem(), key -> new HashMap<>())
                .computeIfAbsent(input.getItemDamage(), key -> new ArrayList<>()),
            output);
    }

    private static void addTo(List<ItemStack> list, ItemStack output) {
        for (ItemStack existing : list) {
            if (ItemStack.areItemStacksEqual(existing, output)) return;
        }
        list.add(output.copy());
    }

    public void addSource(Function<ItemStack, List<ItemStack>> source) {
        this.sources.add(source);
    }

    /** The items with recipes of their own, without those that only the sources know. */
    public List<ItemStack> getInputs() {
        List<ItemStack> inputs = new ArrayList<>();
        this.recipes.forEach(
            (item, variants) -> variants.keySet()
                .forEach(damage -> inputs.add(new ItemStack(item, 1, damage))));
        return inputs;
    }

    public boolean hasRecipes(ItemStack input) {
        return !get(input).isEmpty();
    }

    public List<ItemStack> get(ItemStack input) {
        List<ItemStack> result = new ArrayList<>();
        if (input == null || input.getItem() == null) return result;
        Map<Integer, List<ItemStack>> variants = this.recipes.get(input.getItem());
        if (variants != null && variants.containsKey(input.getItemDamage())) {
            result.addAll(variants.get(input.getItemDamage()));
        }
        for (Function<ItemStack, List<ItemStack>> source : this.sources) {
            for (ItemStack output : source.apply(input)) addTo(result, output);
        }
        return result;
    }
}
