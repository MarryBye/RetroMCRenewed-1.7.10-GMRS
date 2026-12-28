package com.marrybye.retromcrenewed.modules.emi.client.bom;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

public class FractionalMaterialCost {

    public EmiIngredient ingredient;
    public float amount;

    public FractionalMaterialCost(EmiIngredient ingredient, float amount) {
        this.ingredient = ingredient;
        this.amount = amount;
    }
}
