package com.marrybye.retromcrenewed.modules.emi.client.bom;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

public class FlatMaterialCost {

    public EmiIngredient ingredient;
    public long amount;

    public FlatMaterialCost(EmiIngredient ingredient, long amount) {
        this.ingredient = ingredient;
        this.amount = amount;
    }

    public long getEffectiveAmount() {
        return amount;
    }
}
