package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiInfoRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiWorldInteractionRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.config.FluidUnit;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.ModFiles;

/**
 * Ways of other mods to get something that are no recipes, in {@code ways/<mod>.json}, see {@link ModFiles}: what is
 * used up ({@code in}), what is only needed ({@code with}) and what comes {@code out}. Liquids are
 * {@code fluid:<name>}. The text {@code way.<mod>.<name>} in the language files says more; a way that has nothing but
 * the text needs neither {@code in} nor {@code with}.
 */
final class WaySupport {

    private static final String FLUID = "fluid:";

    private WaySupport() {}

    static void register(EmiRegistry registry) {
        ModFiles.read("ways", (id, way) -> add(registry, id, way));
    }

    private static void add(EmiRegistry registry, String id, JsonObject way) {
        List<EmiStack> made = toStacks(way.get("out"));
        List<EmiStack> used = toStacks(way.get("in"));
        List<EmiStack> needed = toStacks(way.get("with"));
        if (!used.isEmpty() || !needed.isEmpty()) for (EmiStack result : made) {
            EmiWorldInteractionRecipe.Builder recipe = EmiWorldInteractionRecipe.builder()
                .id(Emi.id("way", id, made.indexOf(result)));
            List<EmiStack> right = new ArrayList<>(needed);
            if (used.isEmpty()) recipe.leftInput(right.remove(0), slot -> slot.catalyst(true));
            for (EmiStack stack : used) recipe.leftInput(stack);
            for (EmiStack stack : right) recipe.rightInput(stack, true);
            registry.addRecipe(
                recipe.output(result)
                    .build());
        }
        String text = "way." + id;
        if (StatCollector.canTranslate(text)) registry.addRecipe(
            new EmiInfoRecipe(
                new ArrayList<>(made),
                Collections.singletonList(Text.translatable(text)),
                Emi.id("way", id)));
    }

    private static List<EmiStack> toStacks(JsonElement names) {
        List<EmiStack> stacks = new ArrayList<>();
        for (String name : ModFiles.toTexts(names)) {
            if (!name.startsWith(FLUID)) {
                stacks.add(EmiStack.of(ModFiles.toItem(name)));
                continue;
            }
            Fluid fluid = FluidRegistry.getFluid(name.substring(FLUID.length()));
            if (fluid == null) throw new IllegalArgumentException("no " + name);
            stacks.add(EmiStack.of(fluid, FluidUnit.BUCKET));
        }
        return stacks;
    }
}
