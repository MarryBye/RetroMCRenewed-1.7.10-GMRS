package com.marrybye.retromcrenewed.api.emi.recipe;

import java.util.Comparator;
import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipeSorter;

public class EmiRecipeSorting {

    private static final Comparator<EmiRecipe> NONE = (a, b) -> 0;

    public static Comparator<EmiRecipe> none() {
        return NONE;
    }

    public static Comparator<EmiRecipe> identifier() {
        return (ar, br) -> {
            ResourceLocation a = ar.getId();
            ResourceLocation b = br.getId();
            if (a == null) {
                if (b == null) {
                    return 0;
                } else {
                    return 1;
                }
            } else if (b == null) {
                return -1;
            }
            int paths = a.getResourcePath()
                .compareTo(b.getResourcePath());
            return paths != 0 ? paths
                : a.getResourceDomain()
                    .compareTo(b.getResourceDomain());
        };
    }

    public static Comparator<EmiRecipe> compareOutputThenInput() {
        return (a, b) -> {
            int comp = compareStacks(EmiRecipeSorter.getOutput(a), EmiRecipeSorter.getOutput(b));
            if (comp != 0) {
                return comp;
            }
            return compareStacks(EmiRecipeSorter.getInput(a), EmiRecipeSorter.getInput(b));
        };
    }

    public static Comparator<EmiRecipe> compareInputThenOutput() {
        return (a, b) -> {
            int comp = compareStacks(EmiRecipeSorter.getInput(a), EmiRecipeSorter.getInput(b));
            if (comp != 0) {
                return comp;
            }
            return compareStacks(EmiRecipeSorter.getOutput(a), EmiRecipeSorter.getOutput(b));
        };
    }

    private static int compareStacks(List<Integer> a, List<Integer> b) {
        int min = Math.min(a.size(), b.size());
        for (int i = 0; i < min; i++) {
            int comparison = Integer.compare(a.get(i), b.get(i));
            if (comparison != 0) {
                return comparison;
            }
        }
        return Integer.compare(a.size(), b.size());
    }
}
