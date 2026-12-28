package com.marrybye.retromcrenewed.modules.emi.client.stack.serializer;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.FluidEmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiStackSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public class FluidEmiStackSerializer implements EmiStackSerializer<FluidEmiStack> {

    @Override
    public String getType() {
        return "fluid";
    }

    @Override
    public EmiStack create(ResourceLocation id, NBTTagCompound componentChanges, long amount, int subtype) {
        return EmiStack.of(
            EmiPort.getFluidRegistry()
                .get(id.getResourcePath()),
            componentChanges,
            amount);
    }
}
