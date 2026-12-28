package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

/** A fluid where a plugin wants an item. It is never in the game, so it needs no id. */
public class ItemFluidDisplay extends Item {

    private static final ItemFluidDisplay INSTANCE = new ItemFluidDisplay();

    public static ItemStack createStack(FluidStack fluid) {
        if (fluid == null) return null;
        ItemStack stack = new ItemStack(INSTANCE);
        stack.setTagCompound(fluid.writeToNBT(new NBTTagCompound()));
        return stack;
    }

    /** Null if it is something else. */
    public static FluidStack getFluid(ItemStack stack) {
        return stack != null && stack.getItem() == INSTANCE ? FluidStack.loadFluidStackFromNBT(stack.getTagCompound())
            : null;
    }
}
