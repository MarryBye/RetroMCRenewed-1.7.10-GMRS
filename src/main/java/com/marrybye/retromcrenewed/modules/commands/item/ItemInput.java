package com.marrybye.retromcrenewed.modules.commands.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** An item with its damage and NBT. */
public final class ItemInput {

    private final Item item;
    private final int damage;
    private final NBTTagCompound tag;

    ItemInput(Item item, int damage, NBTTagCompound tag) {
        this.item = item;
        this.damage = damage;
        this.tag = tag;
    }

    public Item getItem() {
        return this.item;
    }

    public ItemStack createStack(int count) {
        ItemStack stack = new ItemStack(this.item, count, this.damage);
        if (this.tag != null) stack.setTagCompound((NBTTagCompound) this.tag.copy());
        return stack;
    }
}
