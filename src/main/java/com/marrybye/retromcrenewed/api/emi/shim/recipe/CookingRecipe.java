package com.marrybye.retromcrenewed.api.emi.shim.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;

public class CookingRecipe {

    /** Of the furnace, in ticks. */
    public static final int FURNACE_TIME = 200;
    private final EmiIngredient input;
    private final ItemStack output;
    private final float experience;
    private final int time;
    private final ResourceLocation id;

    public CookingRecipe(ItemStack input, EmiIngredient ingredient, ItemStack output, float experience) {
        this(ingredient, output, experience, FURNACE_TIME, createId("emi", "furnace", input, output));
    }

    public CookingRecipe(EmiIngredient input, ItemStack output, float experience, int time, ResourceLocation id) {
        this.input = input;
        this.output = output;
        this.experience = experience;
        this.time = time;
        this.id = id;
    }

    /** @param station what it is cooked in */
    public static ResourceLocation createId(String domain, String station, ItemStack input, ItemStack output) {
        return EmiPort.id(domain, "/" + station + "/" + EmiUtil.subId(input) + "/" + EmiUtil.subId(output));
    }

    public EmiIngredient getIngredients() {
        return input;
    }

    public ItemStack getOutput() {
        return output;
    }

    public float getExperience() {
        return experience;
    }

    public int getCookingTime() {
        return time;
    }

    public ResourceLocation getId() {
        return id;
    }
}
