package com.marrybye.retromcrenewed.modules.emi.client.stack.serializer;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.ItemEmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiStackSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public class ItemEmiStackSerializer implements EmiStackSerializer<ItemEmiStack> {

    @Override
    public String getType() {
        return "item";
    }

    @Override
    public EmiStack create(ResourceLocation id, NBTTagCompound nbt, long amount, int subtype) {
        ItemStack stack = new ItemStack(
            EmiPort.getItemRegistry()
                .getObject(id.toString()),
            1,
            subtype);
        stack.setTagCompound(nbt);
        return EmiStack.of(stack, amount);
    }
}
