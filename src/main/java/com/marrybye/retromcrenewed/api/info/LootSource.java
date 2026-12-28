package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

/** Something that gives random things: the chests of a structure, a trade with piglins, a fishing rod. */
public final class LootSource {

    private static final int CHEST_SIZE = 27;

    private final String id;
    private final Supplier<ItemStack> icon;
    private final Function<Random, List<ItemStack>> roll;
    private Supplier<ItemStack> price = () -> null;
    private String name;

    private LootSource(String id, Supplier<ItemStack> icon, Function<Random, List<ItemStack>> roll) {
        this.id = id;
        this.icon = icon;
        this.roll = roll;
        this.name = "loot." + id;
    }

    /**
     * @param id   its name is {@code loot.<id>} in the language files
     * @param icon what stands for it, such as the chest
     * @param roll what comes out once. It is asked many times to find out the chances
     */
    public static LootSource of(String id, Supplier<ItemStack> icon, Function<Random, List<ItemStack>> roll) {
        return new LootSource(id, icon, roll);
    }

    /** @param fill puts the things into an empty chest */
    public static LootSource ofChest(String id, Supplier<ItemStack> icon, BiConsumer<IInventory, Random> fill) {
        return of(id, icon, random -> {
            IInventory chest = new InventoryBasic("", false, CHEST_SIZE);
            fill.accept(chest, random);
            return getContent(chest);
        });
    }

    public static List<ItemStack> getContent(IInventory chest) {
        List<ItemStack> content = new ArrayList<>();
        for (int i = 0; i < chest.getSizeInventory(); i++) {
            ItemStack stack = chest.getStackInSlot(i);
            if (stack != null) content.add(stack);
        }
        return content;
    }

    /** The key of its name, if several sources have the same. */
    public LootSource name(String key) {
        this.name = key;
        return this;
    }

    /** What has to be given for it. */
    public LootSource price(Supplier<ItemStack> price) {
        this.price = price;
        return this;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public ItemStack getIcon() {
        return this.icon.get();
    }

    /** Null if it costs nothing. */
    public ItemStack getPrice() {
        return this.price.get();
    }

    public List<ItemStack> roll(Random random) {
        return this.roll.apply(random);
    }
}
