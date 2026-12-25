package com.marrybye.retromcrenewed.modules.potions;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Eight arrows around a lingering potion. */
public class RecipeTippedArrow implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        for (int slot = 0; slot < 9; ++slot) {
            ItemStack stack = grid.getStackInRowAndColumn(slot % 3, slot / 3);
            if (stack == null || stack.getItem() != (slot == 4 ? PotionItems.lingeringPotion : Items.arrow))
                return false;
        }
        return true;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack potion = grid.getStackInRowAndColumn(1, 1);
        ItemStack arrows = new ItemStack(PotionItems.tippedArrow, 8, potion.getItemDamage() & ~16384 | 8192);
        if (potion.hasTagCompound()) arrows.setTagCompound(
            (net.minecraft.nbt.NBTTagCompound) potion.getTagCompound()
                .copy());
        return arrows;
    }

    @Override
    public int getRecipeSize() {
        return 9;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(PotionItems.tippedArrow, 8);
    }
}
