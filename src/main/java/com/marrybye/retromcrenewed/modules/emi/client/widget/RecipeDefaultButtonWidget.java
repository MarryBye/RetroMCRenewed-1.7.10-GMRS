package com.marrybye.retromcrenewed.modules.emi.client.widget;

import java.util.List;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM.DefaultStatus;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.config.HelpLevel;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiHistory;
import com.marrybye.retromcrenewed.modules.emi.client.screen.RecipeScreen;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.IngredientTooltipComponent;

public class RecipeDefaultButtonWidget extends RecipeButtonWidget {

    public RecipeDefaultButtonWidget(int x, int y, EmiRecipe recipe) {
        super(x, y, 48, 0, recipe);
    }

    @Override
    public int getTextureOffset(int mouseX, int mouseY) {
        int v = super.getTextureOffset(mouseX, mouseY);
        v += switch (BoM.getRecipeStatus(recipe)) {
            case EMPTY -> 0;
            case PARTIAL -> 60;
            case FULL -> 36;
        };
        return v;
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        List<TooltipComponent> list = Lists.newArrayList();
        switch (BoM.getRecipeStatus(recipe)) {
            case PARTIAL:
                List<EmiStack> stacks = Lists.newArrayList();
                for (EmiStack stack : recipe.getOutputs()) {
                    if (BoM.getRecipe(stack) == recipe) {
                        stacks.add(stack);
                    }
                }
                if (stacks.size() > 0) {
                    list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.set_default"))));
                    list.add(
                        TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.current_defaults"))));
                    list.add(new IngredientTooltipComponent(stacks));
                    break;
                }
            case EMPTY:
                list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.set_default"))));
                break;
            case FULL:
                list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.unset_default"))));
                break;
        }
        if (recipe.getOutputs()
            .size() > 1 && EmiConfig.helpLevel.has(HelpLevel.NORMAL)
            && EmiConfig.defaultStack.isBound()) {
            list.add(
                TooltipComponent.of(
                    EmiPort.ordered(
                        EmiPort.translatable("tooltip.emi.set_default_stack", EmiConfig.defaultStack.getBindText()))));
        }
        return list;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (BoM.getRecipeStatus(recipe) == DefaultStatus.FULL) {
            BoM.removeRecipe(recipe);
        } else {
            BoM.addRecipe(recipe);
        }
        this.playButtonSound();
        if (RecipeScreen.resolve != null) {
            EmiHistory.pop();
        }
        return true;
    }
}
