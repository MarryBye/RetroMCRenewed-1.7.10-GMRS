package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

/** Knows items that stand for something else, such as a fluid. */
public interface IStackStringifyHandler {

    NBTTagCompound convertItemStackToNBT(ItemStack stack, boolean saveStackSize);

    ItemStack convertNBTToItemStack(NBTTagCompound tag);

    FluidStack getFluid(ItemStack stack);
}
