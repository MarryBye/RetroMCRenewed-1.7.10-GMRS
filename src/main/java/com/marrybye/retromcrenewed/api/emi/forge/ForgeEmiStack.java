package com.marrybye.retromcrenewed.api.emi.forge;

import net.minecraftforge.fluids.FluidStack;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public final class ForgeEmiStack {

    public static EmiStack of(FluidStack stack) {
        return EmiStack.of(stack.getFluid(), stack.tag, stack.amount);
    }
}
