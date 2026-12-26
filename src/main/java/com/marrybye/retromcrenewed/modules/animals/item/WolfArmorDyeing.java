package com.marrybye.retromcrenewed.modules.animals.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipesArmorDyes;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.animals.AnimalItems;

/** Dyes mix on wolf armor as on leather: the recipe of leather gets a cap of the same colour in its place. */
public final class WolfArmorDyeing extends RecipesArmorDyes {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        InventoryCrafting leather = replace(grid);
        return leather != null && super.matches(leather, world);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        InventoryCrafting leather = replace(grid);
        ItemStack cap = leather == null ? null : super.getCraftingResult(leather);
        if (cap == null) return null;
        ItemStack armor = find(grid).copy();
        armor.stackSize = 1;
        ItemWolfArmor.setColor(armor, Items.leather_helmet.getColor(cap));
        return armor;
    }

    private static ItemStack find(InventoryCrafting grid) {
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack != null && stack.getItem() == AnimalItems.wolfArmor) return stack;
        }
        return null;
    }

    /** Null without wolf armor. With two of them there are two caps, which the recipe refuses. */
    private static InventoryCrafting replace(InventoryCrafting grid) {
        if (find(grid) == null) return null;
        InventoryCrafting copy = new InventoryCrafting(new Nothing(), grid.getSizeInventory(), 1);
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack != null && stack.getItem() == AnimalItems.wolfArmor) {
                int color = ItemWolfArmor.getColor(stack);
                stack = new ItemStack(Items.leather_helmet);
                if (color >= 0) Items.leather_helmet.func_82813_b(stack, color);
            }
            copy.setInventorySlotContents(slot, stack);
        }
        return copy;
    }

    private static final class Nothing extends Container {

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return false;
        }

        @Override
        public void onCraftMatrixChanged(IInventory inventory) {}
    }
}
