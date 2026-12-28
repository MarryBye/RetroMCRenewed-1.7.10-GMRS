package com.marrybye.retromcrenewed.modules.emi.client.widget;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.renderer.GlStateManager;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class RecipeBackground extends Widget {

    private static final ResourceLocation TEXTURE = EmiPort.id("retromcrenewed", "textures/gui/emi/background.png");
    private final int x, y, width, height;

    public RecipeBackground(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public Bounds getBounds() {
        return Bounds.EMPTY;
    }

    @Override
    public void render(DrawContext raw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        context.push();
        GlStateManager.enableAlpha();
        EmiRenderHelper.drawNinePatch(context, TEXTURE, x, y, width, height, 27, 0, 4, 1);
        GlStateManager.disableAlpha();
        context.pop();
    }
}
