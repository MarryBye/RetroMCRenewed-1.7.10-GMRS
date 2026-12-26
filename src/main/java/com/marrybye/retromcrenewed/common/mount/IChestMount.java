package com.marrybye.retromcrenewed.common.mount;

import net.minecraft.item.ItemStack;

/** An animal that is ridden, with a saddle or harness and a chest or bags. */
public interface IChestMount {

    MountChest getMountChest();

    /** The saddle or harness that it wears, or null. */
    ItemStack getGear();

    void setGear(ItemStack stack);

    boolean isGear(ItemStack stack);

    boolean canTakeGear();

    /** Its outline is in the empty slot. */
    ItemStack getGearExample();

    /** What it carries instead of a chest, or null. Its outline is in the empty slot. */
    default ItemStack getChestExample() {
        return null;
    }
}
