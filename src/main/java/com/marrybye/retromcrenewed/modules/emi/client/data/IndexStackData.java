package com.marrybye.retromcrenewed.modules.emi.client.data;

import java.util.List;
import java.util.function.Predicate;

import com.github.bsideup.jabel.Desugar;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

@Desugar
public record IndexStackData(boolean disable, List<Added> added, List<EmiIngredient> removed, List<Filter> filters) {

    @Desugar
    public static record Added(EmiIngredient added, EmiIngredient after) {}

    @Desugar
    public static record Filter(Predicate<String> filter) {}
}
