package com.marrybye.retromcrenewed.modules.emi.client.widget;

import java.util.List;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;

public class RecipeTreeButtonWidget extends RecipeButtonWidget {

    public RecipeTreeButtonWidget(int x, int y, EmiRecipe recipe) {
        super(x, y, 36, 0, recipe);
    }

    @Override
    public int getTextureOffset(int mouseX, int mouseY) {
        int v = super.getTextureOffset(mouseX, mouseY);
        if (BoM.tree != null && BoM.tree.goal.recipe == recipe) {
            v += 36;
        }
        return v;
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        return Immutable.listOf(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.view_tree"))));
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        BoM.setGoal(recipe);
        this.playButtonSound();
        EmiApi.viewRecipeTree();
        return true;
    }
}
