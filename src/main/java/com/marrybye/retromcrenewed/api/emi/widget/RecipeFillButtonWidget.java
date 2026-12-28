package com.marrybye.retromcrenewed.api.emi.widget;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiPlayerInventory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiCraftContext;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiRecipeHandler;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiInput;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipeFiller;
import com.marrybye.retromcrenewed.modules.emi.client.widget.RecipeButtonWidget;

public class RecipeFillButtonWidget extends RecipeButtonWidget {

    private boolean canFill;
    private List<TooltipComponent> tooltip;

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public RecipeFillButtonWidget(int x, int y, EmiRecipe recipe) {
        super(x, y, 24, 0, recipe);
        GuiContainer hs = EmiApi.getHandledScreen();
        EmiRecipeHandler handler = EmiRecipeFiller.getFirstValidHandler(recipe, hs);
        tooltip = Immutable.listOf(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("emi.inapplicable"))));
        if (handler == null) {
            canFill = false;
        } else {
            try {
                EmiPlayerInventory inv = handler.getInventory(hs);
                boolean applicable = handler.supportsRecipe(recipe);
                EmiCraftContext context = new EmiCraftContext<>(hs, inv, EmiCraftContext.Type.FILL_BUTTON);
                canFill = applicable && handler.canCraft(recipe, context);
                if (applicable) {
                    tooltip = handler.getTooltip(recipe, context);
                }
            } catch (Exception e) {
                canFill = false;
                tooltip = Immutable
                    .listOf(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("emi.error.recipe.initialize"))));
            }
        }
    }

    @Override
    public int getTextureOffset(int mouseX, int mouseY) {
        if (!canFill) {
            return 24;
        }
        return super.getTextureOffset(mouseX, mouseY);
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        List<TooltipComponent> list = Lists.newArrayList();
        if (canFill) {
            list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.fill_recipe"))));
        }
        list.addAll(tooltip);
        return list;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (canFill) {
            GuiContainer hs = EmiApi.getHandledScreen();
            if (hs != null && EmiRecipeFiller.performFill(
                recipe,
                hs,
                EmiCraftContext.Type.FILL_BUTTON,
                EmiCraftContext.Destination.NONE,
                EmiInput.isShiftDown() ? Integer.MAX_VALUE : 1)) {
                this.playButtonSound();
                return true;
            }
        }
        return false;
    }
}
