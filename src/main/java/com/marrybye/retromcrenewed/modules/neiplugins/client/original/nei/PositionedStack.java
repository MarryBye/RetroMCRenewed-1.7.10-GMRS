package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.GuiContainerManager;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.Badge;

public class PositionedStack {

    /** A fluid. It is drawn as high as it fills the tank. */
    public static class Tank extends PositionedStack {

        public final List<FluidStack> fluids = new ArrayList<>();
        public int width;
        public int height;
        private int capacity;

        public Tank(Object object, int x, int y, int width, int height, int capacity) {
            super(new ItemStack[0], x, y, false);
            this.width = width;
            this.height = height;
            this.capacity = capacity;
            if (object instanceof FluidStack fluid) this.fluids.add(fluid);
            else if (object instanceof IFluidTank tank && tank.getFluid() != null) this.fluids.add(tank.getFluid());
            else if (object instanceof Iterable<?>all) {
                for (Object entry : all) if (entry instanceof FluidStack fluid) this.fluids.add(fluid);
            } else if (object instanceof FluidStack[]all) this.fluids.addAll(Arrays.asList(all));
        }

        public Tank(Object object, int x, int y, boolean genPerms) {
            this(object, x, y, 16, 16, 0);
        }

        public Tank(Object object, int x, int y) {
            this(object, x, y, true);
        }

        /** 0 if it is always shown as full. */
        public int getCapacity() {
            return this.capacity;
        }

        public Tank setCapacity(int capacity) {
            this.capacity = capacity;
            return this;
        }

        public Tank setFlowingTexture(boolean flowing) {
            return this;
        }

        public Tank setAmountTooltip(boolean shown) {
            return this;
        }

        @Override
        public PositionedStack copy() {
            return new Tank(this.fluids, this.relx, this.rely, this.width, this.height, this.capacity);
        }
    }

    public int relx;
    public int rely;
    public ItemStack[] items;
    /** The one that is shown now. */
    public ItemStack item;
    private boolean permutated;
    protected int chance = 10000;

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
        if (index < 0 || index >= this.items.length || this.items[index] == null) return;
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

    public boolean containsWithNBT(ItemStack ingredient) {
        for (ItemStack stack : this.items) if (NEIServerUtils.areStacksSameTypeCrafting(stack, ingredient)
            && ItemStack.areItemStackTagsEqual(stack, ingredient)) return true;
        return false;
    }

    /** @param chance of 10000 */
    public void setChance(int chance) {
        this.chance = chance;
    }

    public int getChance() {
        return this.chance;
    }

    public List<Badge> getBadges() {
        return Collections.emptyList();
    }

    /** EMI draws the items itself, so this is only for plugins that ask for it. */
    public void draw(int x, int y) {
        GuiContainerManager.drawItem(x, y, this.item);
    }
}
