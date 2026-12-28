package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

public class StackInfo {

    public static FluidStack getFluid(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        if (stack.getItem() instanceof IFluidContainerItem container) return container.getFluid(stack);
        return FluidContainerRegistry.getFluidForFilledItem(stack);
    }

    public static boolean isFluidContainer(ItemStack stack) {
        return stack != null
            && (stack.getItem() instanceof IFluidContainerItem || FluidContainerRegistry.isContainer(stack));
    }

    public static ItemStack withAmount(ItemStack stack, long amount) {
        if (stack == null) return null;
        ItemStack copy = stack.copy();
        copy.stackSize = (int) Math.min(Integer.MAX_VALUE, amount);
        return copy;
    }

    public static int getAmount(ItemStack stack) {
        FluidStack fluid = getFluid(stack);
        return fluid == null ? stack.stackSize : fluid.amount * Math.max(1, stack.stackSize);
    }
}
