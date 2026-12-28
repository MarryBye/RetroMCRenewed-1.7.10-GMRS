package com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class IngredientTooltipComponent implements EmiTooltipComponent {

    private static final ResourceLocation TEXTURE = EmiPort.id("retromcrenewed", "textures/gui/emi/widgets.png");
    private static final int MAX_DISPLAYED = 63;
    private final List<? extends EmiIngredient> ingredients;

    public IngredientTooltipComponent(List<? extends EmiIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    public int getStackWidth() {
        if (ingredients.size() < 4) {
            return ingredients.size();
        } else if (ingredients.size() > 16) {
            return 8;
        } else {
            return 4;
        }
    }

    @Override
    public int getHeight() {
        int s = ingredients.size();
        if (s > MAX_DISPLAYED) {
            s = MAX_DISPLAYED;
        }
        return ((s - 1) / getStackWidth() + 1) * 18;
    }

    @Override
    public int getWidth(FontRenderer fontRenderer) {
        return 18 * getStackWidth();
    }

    @Override
    public void drawTooltip(EmiDrawContext context, TooltipRenderData render) {
        int sw = getStackWidth();
        for (int i = 0; i < ingredients.size() && i < MAX_DISPLAYED; i++) {
            context.drawStack(ingredients.get(i), i % sw * 18, i / sw * 18);
        }
        if (ingredients.size() > MAX_DISPLAYED) {
            context.resetColor();
            context.drawTexture(TEXTURE, getWidth(render.text) - 14, getHeight() - 8, 0, 192, 9, 3);
        }
    }
}
