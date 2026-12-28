package com.marrybye.retromcrenewed.api.emi.widget;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class FillingArrowWidget extends AnimatedTextureWidget {

    public FillingArrowWidget(int x, int y, int time) {
        super(EmiRenderHelper.WIDGETS, x, y, 24, 17, 44, 17, time, true, false, false);
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        context.drawTexture(
            this.texture,
            x,
            y,
            width,
            height,
            u,
            0,
            regionWidth,
            regionHeight,
            textureWidth,
            textureHeight);
        super.render(context.raw(), mouseX, mouseY, delta);
    }
}
