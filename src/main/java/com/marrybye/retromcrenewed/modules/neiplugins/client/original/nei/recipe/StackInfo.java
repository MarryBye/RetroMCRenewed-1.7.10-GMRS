package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.LinkedList;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IStackStringifyHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.item.ItemFluidDisplay;

public class StackInfo {

    public static final LinkedList<IStackStringifyHandler> stackStringifyHandlers = new LinkedList<>();
    /** Stands for the fluid whose number is its damage. */
    private static final String FLUID_OF_GREGTECH = "gregtech:gt.GregTech_FluidDisplay";
    private static final String AMOUNT = "mFluidDisplayAmount";

    /** The fluid that an item only stands for; null if it is an item. */
    public static FluidStack getDisplayedFluid(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        FluidStack fluid = ItemFluidDisplay.getFluid(stack);
        if (fluid != null) return fluid;
        if (!FLUID_OF_GREGTECH.equals(Item.itemRegistry.getNameForObject(stack.getItem()))) return null;
        Fluid kind = FluidRegistry.getFluid(stack.getItemDamage());
        NBTTagCompound tag = stack.getTagCompound();
        return kind == null ? null
            : new FluidStack(kind, tag == null ? 0 : (int) Math.min(Integer.MAX_VALUE, tag.getLong(AMOUNT)));
    }

    public static boolean isFluidDisplayItem(ItemStack stack) {
        return getDisplayedFluid(stack) != null;
    }

    public static boolean equalItemAndNBT(ItemStack first, ItemStack second, boolean useNBT) {
        return first != null && second != null
            && first.isItemEqual(second)
            && (!useNBT || ItemStack.areItemStackTagsEqual(first, second));
    }

    public static FluidStack getFluid(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        FluidStack displayed = getDisplayedFluid(stack);
        if (displayed != null) return displayed;
        for (IStackStringifyHandler handler : stackStringifyHandlers) {
            FluidStack fluid = handler.getFluid(stack);
            if (fluid != null) return fluid;
        }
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
