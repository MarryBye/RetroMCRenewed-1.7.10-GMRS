package com.marrybye.retromcrenewed.modules.emi.client.widget;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class RecipeButtonWidget extends Widget {

    protected final EmiRecipe recipe;
    protected final int x, y, u, v;

    public RecipeButtonWidget(int x, int y, int u, int v, EmiRecipe recipe) {
        this.x = x;
        this.y = y;
        this.u = u;
        this.v = v;
        this.recipe = recipe;
    }

    public int getTextureOffset(int mouseX, int mouseY) {
        if (getBounds().contains(mouseX, mouseY)) {
            return 12;
        } else {
            return 0;
        }
    }

    public void playButtonSound() {
        EmiPort.playClickSound();
    }

    @Override
    public boolean isClickable() {
        return true;
    }

    @Override
    public Bounds getBounds() {
        return new Bounds(x, y, 12, 12);
    }

    @Override
    public void render(DrawContext raw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        context.resetColor();
        context.drawTexture(
            EmiRenderHelper.BUTTONS,
            x,
            y,
            12,
            12,
            u,
            v + getTextureOffset(mouseX, mouseY),
            12,
            12,
            256,
            256);
    }
}
