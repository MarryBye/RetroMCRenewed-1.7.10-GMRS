package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;

/** Short ways to what all kinds of support need. */
public final class Emi {

    private Emi() {}

    /** Paths that begin with a slash are no recipes of the game. */
    static ResourceLocation id(String kind, Object... parts) {
        StringBuilder path = new StringBuilder("/").append(kind);
        for (Object part : parts) path.append('/')
            .append(part instanceof ItemStack stack ? EmiUtil.subId(stack) : part);
        return new ResourceLocation(RetroMCRenewed.MODID, path.toString());
    }

    /** Its name is {@code emi.category.<domain>.<name>}. */
    static EmiRecipeCategory category(String domain, String name, ItemStack icon) {
        return new EmiRecipeCategory(
            new ResourceLocation(domain, name),
            EmiStack.of(icon),
            EmiStack.of(icon),
            EmiRecipeSorting.compareOutputThenInput());
    }

    /** The same for pages that stay in the order in which they are added. */
    static EmiRecipeCategory pages(String name, ItemStack icon) {
        return new EmiRecipeCategory(
            new ResourceLocation("retromcrenewed", name),
            EmiStack.of(icon),
            EmiStack.of(icon),
            EmiRecipeSorting.none());
    }

    static EmiIngredient any(Collection<ItemStack> stacks) {
        return EmiIngredient.of(
            stacks.stream()
                .map(EmiStack::of)
                .collect(Collectors.toList()));
    }

    /** Each kind of thing once, whatever is written on it. */
    static List<EmiStack> kinds(Collection<ItemStack> stacks) {
        return stacks.stream()
            .map(stack -> EmiStack.of(stack))
            .distinct()
            .collect(Collectors.toList());
    }

    /** Stays where it is when something is made with it. */
    static EmiStack kept(ItemStack stack) {
        EmiStack kept = EmiStack.of(stack);
        return kept.setRemainder(EmiStack.of(stack));
    }
}
