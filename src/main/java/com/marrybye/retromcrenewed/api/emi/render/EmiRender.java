package com.marrybye.retromcrenewed.api.emi.render;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class EmiRender {

    public static void renderIngredientIcon(EmiIngredient ingredient, DrawContext draw, int x, int y) {
        EmiRenderHelper.renderIngredient(ingredient, EmiDrawContext.wrap(draw), x, y);
    }

    public static void renderTagIcon(EmiIngredient ingredient, DrawContext draw, int x, int y) {
        EmiRenderHelper.renderTag(ingredient, EmiDrawContext.wrap(draw), x, y);
    }

    public static void renderRemainderIcon(EmiIngredient ingredient, DrawContext draw, int x, int y) {
        EmiRenderHelper.renderRemainder(ingredient, EmiDrawContext.wrap(draw), x, y);
    }

    public static void renderCatalystIcon(EmiIngredient ingredient, DrawContext draw, int x, int y) {
        EmiRenderHelper.renderCatalyst(ingredient, EmiDrawContext.wrap(draw), x, y);
    }
}
