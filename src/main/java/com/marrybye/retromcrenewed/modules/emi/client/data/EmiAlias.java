package com.marrybye.retromcrenewed.modules.emi.client.data;

import java.util.List;

import com.github.bsideup.jabel.Desugar;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

@Desugar
public record EmiAlias(List<EmiIngredient> stacks, List<String> keys) {

    @Desugar
    public static record Baked(List<EmiIngredient> stacks, List<Text> text) {}
}
