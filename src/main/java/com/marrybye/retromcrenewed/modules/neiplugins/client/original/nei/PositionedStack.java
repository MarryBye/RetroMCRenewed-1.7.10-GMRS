package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class PositionedStack {

    public int relx;
    public int rely;
    public ItemStack[] items;
    /** The one that is shown now. */
    public ItemStack item;
    private boolean permutated;

    public PositionedStack(Object object, int x, int y, boolean genPerms) {
        this.items = NEIServerUtils.extractRecipeItems(object);
        this.relx = x;
        this.rely = y;
        if (genPerms) this.generatePermutations();
        else this.setPermutationToRender(0);
    }

    public PositionedStack(Object object, int x, int y) {
        this(object, x, y, true);
    }

    /** Every kind of what stands for all of them. */
    public void generatePermutations() {
        if (this.permutated) return;
        List<ItemStack> all = new ArrayList<>();
        for (ItemStack stack : this.items) {
            if (stack == null || stack.getItem() == null) continue;
            if (stack.getItemDamage() != OreDictionary.WILDCARD_VALUE) {
                all.add(stack.copy());
                continue;
            }
            List<ItemStack> kinds = ItemList.itemMap.get(stack.getItem());
            for (ItemStack kind : kinds) {
                ItemStack copy = kind.copy();
                copy.stackSize = stack.stackSize;
                all.add(copy);
            }
            if (kinds.isEmpty()) {
                ItemStack only = new ItemStack(stack.getItem(), stack.stackSize);
                only.stackTagCompound = stack.stackTagCompound;
                all.add(only);
            }
        }
        this.items = all.toArray(new ItemStack[0]);
        this.permutated = true;
        this.setPermutationToRender(0);
    }

    public void setMaxSize(int size) {
        for (ItemStack stack : this.items) if (stack != null && stack.stackSize > size) stack.stackSize = size;
        if (this.item != null && this.item.stackSize > size) this.item.stackSize = size;
    }

    public PositionedStack copy() {
        return new PositionedStack(this.items, this.relx, this.rely);
    }

    public void setPermutationToRender(int index) {
        if (index >= this.items.length || this.items[index] == null) return;
        this.item = this.items[index].copy();
        if (this.item.getItemDamage() == OreDictionary.WILDCARD_VALUE) this.item.setItemDamage(0);
    }

    public boolean setPermutationToRender(ItemStack ingredient) {
        for (int i = 0; i < this.items.length; i++)
            if (NEIServerUtils.areStacksSameTypeCrafting(this.items[i], ingredient)) {
                this.setPermutationToRender(i);
                return true;
            }
        return false;
    }

    public boolean contains(ItemStack ingredient) {
        for (ItemStack stack : this.items) if (NEIServerUtils.areStacksSameTypeCrafting(stack, ingredient)) return true;
        return false;
    }

    public boolean contains(Item ingredient) {
        for (ItemStack stack : this.items) if (stack != null && stack.getItem() == ingredient) return true;
        return false;
    }
}
