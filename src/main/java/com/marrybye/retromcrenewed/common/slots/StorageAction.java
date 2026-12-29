package com.marrybye.retromcrenewed.common.slots;

import net.minecraft.item.ItemStack;

/** Something that a worn storage can do besides holding items, with a button beside the inventory. */
public final class StorageAction {

    private final ItemStack icon;
    private final Runnable action;

    public StorageAction(ItemStack icon, Runnable action) {
        this.icon = icon;
        this.action = action;
    }

    public ItemStack getIcon() {
        return this.icon;
    }

    public void run() {
        this.action.run();
    }
}
