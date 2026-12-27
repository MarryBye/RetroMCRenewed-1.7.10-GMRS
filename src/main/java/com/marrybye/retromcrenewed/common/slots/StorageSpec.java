package com.marrybye.retromcrenewed.common.slots;

import java.util.function.Predicate;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * A storage that is worn: a quiver, a bundle, a satchel. Once it is in {@link StorageTrinkets}, the inventory has a tab
 * for it, items can be stowed in it, and it collects what the player picks up. What fits is decided by
 * {@link IItemWithSlots}.
 */
public final class StorageSpec {

    private final Item item;
    private int priority;
    private ItemStack icon;
    private Predicate<ItemStack> favourite = stack -> false;
    private boolean collects;

    public StorageSpec(Item item) {
        this.item = item;
    }

    /** The storage with the highest one gets the items first. */
    public StorageSpec priority(int value) {
        this.priority = value;
        return this;
    }

    /** The tab always has this icon instead of the item. */
    public StorageSpec icon(ItemStack stack) {
        this.icon = stack;
        return this;
    }

    /** Things that belong here rather than into any other storage. */
    public StorageSpec favourite(Predicate<ItemStack> filter) {
        this.favourite = filter;
        return this;
    }

    /** Takes what the player picks up, if it has the same already or if the inventory is full. */
    public StorageSpec collects() {
        this.collects = true;
        return this;
    }

    public boolean matches(ItemStack holder) {
        return holder != null && holder.getItem() == this.item;
    }

    /** @param worn the storage, or null if there is none */
    public ItemStack getIcon(ItemStack worn) {
        if (this.icon != null) return this.icon;
        return worn == null ? new ItemStack(this.item) : worn;
    }

    public String getName() {
        return new ItemStack(this.item).getDisplayName();
    }

    public int getPriority() {
        return this.priority;
    }

    public boolean isFavourite(ItemStack stack) {
        return this.favourite.test(stack);
    }

    public boolean isCollecting() {
        return this.collects;
    }
}
