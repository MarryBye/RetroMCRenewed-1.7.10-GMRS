package com.marrybye.retromcrenewed.modules.emi.client.runtime.dev;

import java.util.Set;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;

public class EmiDev {

    public static Set<ResourceLocation> duplicateRecipeIds = Immutable.setOf();
    public static Set<ResourceLocation> incorrectRecipeIds = Immutable.setOf();
}
